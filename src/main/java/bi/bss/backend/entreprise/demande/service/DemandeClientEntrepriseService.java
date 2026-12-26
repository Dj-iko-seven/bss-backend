package bi.bss.backend.entreprise.demande.service;

import bi.bss.backend.common.exception.AccesRefuseException;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.entreprise.demande.dto.DemandeClientDtos;
import bi.bss.backend.entreprise.demande.entity.DemandeClientEntreprise;
import bi.bss.backend.entreprise.demande.repository.DemandeClientEntrepriseRepository;
import bi.bss.backend.marche.produit.entity.Produit;
import bi.bss.backend.marche.produit.repository.ProduitRepository;
import bi.bss.backend.profil.entity.ProfilEntreprise;
import bi.bss.backend.profil.repository.ProfilEntrepriseRepository;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DemandeClientEntrepriseService {
    private final DemandeClientEntrepriseRepository demandeRepository;
    private final ProfilEntrepriseRepository profilRepository;
    private final ProduitRepository produitRepository;
    private final UtilisateurRepository utilisateurRepository;

    public DemandeClientDtos.DemandeReponse creer(Long clientId, Long entrepriseId,
                                                  DemandeClientDtos.CreerRequete requete) {
        ProfilEntreprise profil = profilRepository.findById(entrepriseId)
                .orElseThrow(() -> new RessourceNotFoundException("Profil entreprise", entrepriseId));
        if (profil.getUtilisateur().getId().equals(clientId)) {
            throw new AccesRefuseException("Une entreprise ne peut pas s'envoyer une demande client");
        }
        DemandeClientEntreprise demande = new DemandeClientEntreprise();
        demande.setProfilEntreprise(profil);
        demande.setClient(utilisateurRepository.findById(clientId)
                .orElseThrow(() -> new RessourceNotFoundException("Utilisateur", clientId)));
        if (requete.produitId() != null) {
            Produit produit = produitRepository.findById(requete.produitId())
                    .orElseThrow(() -> new RessourceNotFoundException("Produit", requete.produitId()));
            if (!produit.getVendeurUtilisateur().getId().equals(profil.getUtilisateur().getId())) {
                throw new AccesRefuseException("Ce produit n'appartient pas à cette entreprise");
            }
            demande.setProduit(produit);
        }
        demande.setSujet(requete.sujet().trim());
        demande.setMessage(requete.message().trim());
        return mapper(demandeRepository.save(demande));
    }

    @Transactional(readOnly = true)
    public List<DemandeClientDtos.DemandeReponse> mesDemandesClient(Long clientId) {
        return demandeRepository.findByClientIdOrderByDateCreationDesc(clientId).stream().map(this::mapper).toList();
    }

    @Transactional(readOnly = true)
    public List<DemandeClientDtos.DemandeReponse> demandesEntreprise(Long utilisateurId) {
        ProfilEntreprise profil = profil(utilisateurId);
        return demandeRepository.findByProfilEntrepriseIdOrderByDateCreationDesc(profil.getId())
                .stream().map(this::mapper).toList();
    }

    public DemandeClientDtos.DemandeReponse repondre(Long utilisateurId, Long id,
                                                     DemandeClientDtos.ReponseRequete requete) {
        ProfilEntreprise profil = profil(utilisateurId);
        DemandeClientEntreprise demande = demandeRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Demande client", id));
        if (!demande.getProfilEntreprise().getId().equals(profil.getId())) {
            throw new AccesRefuseException("Cette demande ne concerne pas votre entreprise");
        }
        demande.setStatut(requete.statut());
        demande.setReponseEntreprise(requete.reponse());
        if (requete.reponse() != null && !requete.reponse().isBlank()) demande.setDateReponse(Instant.now());
        return mapper(demandeRepository.save(demande));
    }

    private ProfilEntreprise profil(Long utilisateurId) {
        return profilRepository.findByUtilisateurId(utilisateurId)
                .orElseThrow(() -> new RessourceNotFoundException("Profil entreprise"));
    }

    private DemandeClientDtos.DemandeReponse mapper(DemandeClientEntreprise d) {
        return new DemandeClientDtos.DemandeReponse(d.getId(), d.getReferencePublique(), d.getProfilEntreprise().getId(),
                d.getProfilEntreprise().getNomCommercial() == null ? d.getProfilEntreprise().getNomOfficiel()
                        : d.getProfilEntreprise().getNomCommercial(),
                d.getClient().getId(), d.getProduit() == null ? null : d.getProduit().getId(),
                d.getProduit() == null ? null : d.getProduit().getNom(), d.getSujet(), d.getMessage(), d.getStatut(),
                d.getReponseEntreprise(), d.getDateCreation(), d.getDateReponse());
    }
}
