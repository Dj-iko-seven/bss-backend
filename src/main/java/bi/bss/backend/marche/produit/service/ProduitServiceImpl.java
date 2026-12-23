package bi.bss.backend.marche.produit.service;

import bi.bss.backend.abonnement.souscription.service.AbonnementService;
import bi.bss.backend.marche.categorie.entity.CategorieProduit;
import bi.bss.backend.marche.categorie.repository.CategorieProduitRepository;
import bi.bss.backend.marche.produit.dto.request.CreerProduitRequest;
import bi.bss.backend.marche.produit.dto.request.MettreAJourProduitRequest;
import bi.bss.backend.marche.produit.dto.response.ProduitResponse;
import bi.bss.backend.marche.produit.entity.Produit;
import bi.bss.backend.marche.produit.repository.ProduitRepository;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ProduitServiceImpl implements ProduitService {

    private final ProduitRepository produitRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final CategorieProduitRepository categorieProduitRepository;
    private final AbonnementService abonnementService;

    @Override
    @Transactional(readOnly = true)
    public Page<ProduitResponse> listerPublies(Pageable pageable) {
        return produitRepository.findByStatutAndDisponibleTrue(Produit.StatutProduit.PUBLIE, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProduitResponse> mesProduits(Long utilisateurId, Pageable pageable) {
        return produitRepository.findByVendeurUtilisateurId(utilisateurId, pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ProduitResponse obtenirParReference(UUID reference) {
        Produit p = produitRepository.findByReferencePublique(reference)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
        if (Boolean.TRUE.equals(p.getEstSupprimeLogique()) || p.getStatut() != Produit.StatutProduit.PUBLIE) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable");
        }
        return toResponse(p);
    }

    @Override
    @Transactional(readOnly = true)
    public ProduitResponse obtenirParId(Long id) {
        Produit p = produitRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
        if (Boolean.TRUE.equals(p.getEstSupprimeLogique()) || p.getStatut() != Produit.StatutProduit.PUBLIE) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable");
        }
        return toResponse(p);
    }

    @Override
    public ProduitResponse creer(Long utilisateurId, CreerProduitRequest req) {
        Utilisateur vendeur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
        Produit p = new Produit();
        p.setVendeurUtilisateur(vendeur);
        p.setCreePar(utilisateurId);
        applyCommon(p, req.nom(), req.description(), req.prix(), req.devise(), req.quantiteDisponible(), req.localisationTextuelle(), req.categorieId());
        p.setStatut(Produit.StatutProduit.BROUILLON);
        p.setEstSupprimeLogique(false);
        return toResponse(produitRepository.save(p));
    }

    @Override
    public ProduitResponse mettreAJour(Long utilisateurId, Long produitId, MettreAJourProduitRequest req) {
        Produit p = requireOwned(utilisateurId, produitId);
        if (p.getStatut() == Produit.StatutProduit.SUPPRIME || Boolean.TRUE.equals(p.getEstSupprimeLogique())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Produit supprime");
        }
        p.setModifiePar(utilisateurId);
        applyCommon(p, req.nom(), req.description(), req.prix(), req.devise(), req.quantiteDisponible(), req.localisationTextuelle(), req.categorieId());
        if (p.getStatut() == Produit.StatutProduit.PUBLIE) {
            p.setStatut(Produit.StatutProduit.EN_ATTENTE_VALIDATION);
            p.setDatePublication(null);
        }
        return toResponse(produitRepository.save(p));
    }

    @Override
    public ProduitResponse publier(Long utilisateurId, Long produitId) {
        Produit p = requireOwned(utilisateurId, produitId);
        if (p.getStatut() == Produit.StatutProduit.EN_ATTENTE_VALIDATION) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Produit deja en attente de moderation");
        }
        if (p.getStatut() != Produit.StatutProduit.BROUILLON && p.getStatut() != Produit.StatutProduit.REFUSE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce produit ne peut pas etre soumis a nouveau");
        }
        long actifs = produitRepository.countByVendeurUtilisateurIdAndStatutInAndEstSupprimeLogiqueFalse(utilisateurId,
                java.util.List.of(Produit.StatutProduit.PUBLIE, Produit.StatutProduit.EN_ATTENTE_VALIDATION));
        if (!abonnementService.peutPublierProduit(utilisateurId, actifs)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Abonnement actif requis ou quota atteint");
        }
        p.setStatut(Produit.StatutProduit.EN_ATTENTE_VALIDATION);
        p.setModifiePar(utilisateurId);
        return toResponse(produitRepository.save(p));
    }

    @Override
    public void supprimerLogiquement(Long utilisateurId, Long produitId) {
        Produit p = requireOwned(utilisateurId, produitId);
        p.setStatut(Produit.StatutProduit.SUPPRIME);
        p.setEstSupprimeLogique(true);
        p.setModifiePar(utilisateurId);
        produitRepository.save(p);
    }

    @Override
    public ProduitResponse modifierDisponibilite(Long utilisateurId, Long produitId, boolean disponible) {
        Produit p = requireOwned(utilisateurId, produitId);
        p.setDisponible(disponible);
        p.setModifiePar(utilisateurId);
        return toResponse(produitRepository.save(p));
    }

    private Produit requireOwned(Long utilisateurId, Long produitId) {
        Produit p = produitRepository.findById(produitId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
        if (!p.getVendeurUtilisateur().getId().equals(utilisateurId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces refuse");
        }
        return p;
    }

    private void applyCommon(Produit p, String nom, String desc, java.math.BigDecimal prix, String devise,
                             Integer qte, String loc, Long catId) {
        p.setNom(nom);
        p.setDescription(desc);
        p.setPrix(prix);
        p.setDevise(devise != null && !devise.isBlank() ? devise : "FBu");
        p.setQuantiteDisponible(qte);
        p.setLocalisationTextuelle(loc);
        if (catId != null) {
            CategorieProduit c = categorieProduitRepository.findById(catId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categorie introuvable"));
            p.setCategorie(c);
        } else {
            p.setCategorie(null);
        }
    }

    private ProduitResponse toResponse(Produit p) {
        return new ProduitResponse(
                p.getId(),
                p.getReferencePublique(),
                p.getVendeurUtilisateur().getId(),
                p.getCategorie() != null ? p.getCategorie().getId() : null,
                p.getNom(),
                p.getDescription(),
                p.getPrix(),
                p.getDevise(),
                p.getQuantiteDisponible(),
                p.getDisponible(),
                p.getLocalisationTextuelle(),
                p.getStatut(),
                p.getDatePublication(),
                p.getDateCreation()
        );
    }
}
