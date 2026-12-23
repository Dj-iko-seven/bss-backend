package bi.bss.backend.marche.moderation.service;

import bi.bss.backend.marche.moderation.dto.DeciderModerationRequest;
import bi.bss.backend.marche.moderation.entity.DecisionModerationProduit;
import bi.bss.backend.marche.moderation.repository.DecisionModerationProduitRepository;
import bi.bss.backend.marche.produit.entity.Produit;
import bi.bss.backend.marche.produit.repository.ProduitRepository;
import bi.bss.backend.marche.signalement.entity.SignalementProduit;
import bi.bss.backend.marche.signalement.repository.SignalementProduitRepository;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import bi.bss.backend.marche.produit.dto.response.ProduitResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
@Transactional
public class ModerationServiceImpl implements ModerationService {

    private final SignalementProduitRepository signalementRepo;
    private final DecisionModerationProduitRepository decisionRepo;
    private final ProduitRepository produitRepo;
    private final UtilisateurRepository utilisateurRepo;

    @Override
    @Transactional(readOnly = true)
    public Page<ProduitResponse> listerProduitsEnAttente(Pageable pageable) {
        return produitRepo.findByStatut(Produit.StatutProduit.EN_ATTENTE_VALIDATION, pageable).map(this::toResponse);
    }

    @Override
    public ProduitResponse deciderProduit(Long adminId, Long produitId, DeciderModerationRequest req) {
        Utilisateur admin = utilisateurRepo.findById(adminId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Admin introuvable"));
        Produit p = produitRepo.findById(produitId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
        String action = req.action() == null ? "" : req.action().trim().toUpperCase();
        DecisionModerationProduit.DecisionModeration decision;
        switch (action) {
            case "APPROUVER" -> {
                verifierEnAttente(p);
                p.setStatut(Produit.StatutProduit.PUBLIE);
                p.setDatePublication(Instant.now());
                decision = DecisionModerationProduit.DecisionModeration.APPROUVER;
            }
            case "REFUSER" -> {
                verifierEnAttente(p);
                p.setStatut(Produit.StatutProduit.REFUSE);
                decision = DecisionModerationProduit.DecisionModeration.REFUSER;
            }
            case "SUSPENDRE" -> {
                if (p.getStatut() != Produit.StatutProduit.PUBLIE) throw new ResponseStatusException(HttpStatus.CONFLICT, "Seul un produit publie peut etre suspendu");
                p.setStatut(Produit.StatutProduit.SUSPENDU);
                decision = DecisionModerationProduit.DecisionModeration.SUSPENDRE;
            }
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Action attendue: APPROUVER, REFUSER ou SUSPENDRE");
        }
        DecisionModerationProduit historique = new DecisionModerationProduit();
        historique.setProduit(p); historique.setModerateur(admin); historique.setDecision(decision.name()); historique.setMotif(req.commentaire());
        decisionRepo.save(historique);
        return toResponse(produitRepo.save(p));
    }

    private void verifierEnAttente(Produit produit) {
        if (produit.getStatut() != Produit.StatutProduit.EN_ATTENTE_VALIDATION) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Produit non soumis a moderation");
        }
    }

    private ProduitResponse toResponse(Produit p) {
        return new ProduitResponse(p.getId(), p.getReferencePublique(), p.getVendeurUtilisateur().getId(),
                p.getCategorie() == null ? null : p.getCategorie().getId(), p.getNom(), p.getDescription(), p.getPrix(),
                p.getDevise(), p.getQuantiteDisponible(), p.getDisponible(), p.getLocalisationTextuelle(), p.getStatut(),
                p.getDatePublication(), p.getDateCreation());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SignalementProduit> listerSignalements(String statut) {
        List<SignalementProduit> all = signalementRepo.findAll();
        if (statut == null || statut.isBlank()) {
            return all;
        }
        return all.stream().filter(s -> statut.equalsIgnoreCase(s.getStatut())).toList();
    }

    @Override
    public DecisionModerationProduit deciderSignalement(Long adminId, Long signalementId, DeciderModerationRequest req) {
        Utilisateur admin = utilisateurRepo.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Admin introuvable"));
        SignalementProduit sig = signalementRepo.findById(signalementId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Signalement introuvable"));
        Produit p = sig.getProduit();

        DecisionModerationProduit d = new DecisionModerationProduit();
        d.setProduit(p);
        d.setModerateur(admin);
        String action = req.action() == null ? "" : req.action().toUpperCase();
        if ("REJETER".equals(action)) {
            sig.setStatut(SignalementProduit.StatutSignalement.REJETE.name());
            sig.setTraitePar(admin);
            sig.setDateTraitement(Instant.now());
            d.setDecision(DecisionModerationProduit.DecisionModeration.REJETER_SIGNALEMENT.name());
        } else if ("MASQUER".equals(action)) {
            d.setDecision(DecisionModerationProduit.DecisionModeration.MASQUER.name());
            p.setStatut(Produit.StatutProduit.MASQUE);
            produitRepo.save(p);
        } else if ("RETIRER".equals(action) || "SUPPRIMER".equals(action)) {
            d.setDecision(DecisionModerationProduit.DecisionModeration.SUPPRIMER_LOGIQUEMENT.name());
            p.setStatut(Produit.StatutProduit.SUPPRIME);
            p.setEstSupprimeLogique(true);
            produitRepo.save(p);
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Action attendue: REJETER, MASQUER ou RETIRER");
        }
        if (!"REJETER".equals(action)) {
            sig.setStatut(SignalementProduit.StatutSignalement.TRAITE.name());
            sig.setTraitePar(admin);
            sig.setDateTraitement(Instant.now());
        }
        d.setMotif(req.commentaire());
        decisionRepo.save(d);

        signalementRepo.save(sig);

        return d;
    }
}
