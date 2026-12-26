package bi.bss.backend.entreprise.service;

import bi.bss.backend.abonnement.souscription.entity.Souscription;
import bi.bss.backend.abonnement.souscription.repository.SouscriptionRepository;
import bi.bss.backend.entreprise.demande.dto.DemandeClientDtos;
import bi.bss.backend.entreprise.demande.repository.DemandeClientEntrepriseRepository;
import bi.bss.backend.paiement.transaction.entity.TransactionPaiement;
import bi.bss.backend.paiement.transaction.repository.TransactionPaiementRepository;
import bi.bss.backend.profil.entity.ProfilEntreprise;
import bi.bss.backend.profil.repository.ProfilEntrepriseRepository;
import bi.bss.backend.marche.produit.entity.Produit;
import bi.bss.backend.marche.produit.repository.ProduitRepository;
import bi.bss.backend.appeldoffres.entity.AppelOffres;
import bi.bss.backend.appeldoffres.repository.AppelOffresRepository;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EntrepriseTableauDeBordService {
    private final ProfilEntrepriseRepository profilRepository;
    private final ProduitRepository produitRepository;
    private final DemandeClientEntrepriseRepository demandeRepository;
    private final TransactionPaiementRepository paiementRepository;
    private final SouscriptionRepository souscriptionRepository;
    private final AppelOffresRepository appelOffresRepository;

    public DemandeClientDtos.TableauDeBordReponse tableauDeBord(Long utilisateurId) {
        ProfilEntreprise profil = profil(utilisateurId);
        Long vendeurId = profil.getUtilisateur().getId();
        List<TransactionPaiement> paiements = paiementRepository.findByUtilisateurIdOrderByDateCreationDesc(vendeurId)
                .stream().filter(t -> TransactionPaiement.StatutTransaction.SUCCESS.name().equals(t.getStatut())).toList();
        BigDecimal montant = paiements.stream().map(TransactionPaiement::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Instant expiration = souscriptionRepository
                .findFirstByUtilisateurIdAndStatutOrderByDateFinDesc(vendeurId, Souscription.StatutSouscription.ACTIVE.name())
                .map(Souscription::getDateFin).orElse(null);
        return new DemandeClientDtos.TableauDeBordReponse(
                produitRepository.countByVendeurUtilisateurIdAndEstSupprimeLogiqueFalse(vendeurId),
                produitRepository.countByVendeurUtilisateurIdAndStatutAndEstSupprimeLogiqueFalse(vendeurId, Produit.StatutProduit.PUBLIE),
                produitRepository.countByVendeurUtilisateurIdAndStatutAndEstSupprimeLogiqueFalse(vendeurId, Produit.StatutProduit.EN_ATTENTE_VALIDATION),
                demandeRepository.countByProfilEntrepriseId(profil.getId()),
                demandeRepository.countByProfilEntrepriseIdAndStatut(profil.getId(),
                        bi.bss.backend.entreprise.demande.entity.DemandeClientEntreprise.Statut.NOUVELLE),
                (long) paiements.size(), montant, expiration);
    }

    public List<DemandeClientDtos.RecommandationReponse> recommandations(Long utilisateurId) {
        ProfilEntreprise profil = profil(utilisateurId);
        String secteur = normaliser(profil.getSecteurActivite());
        List<String> motsCles = Arrays.stream(secteur.split("[\\s,/;-]+"))
                .filter(mot -> mot.length() >= 3).distinct().toList();
        return appelOffresRepository.findByStatutAndEstSupprimeLogiqueFalse(
                        AppelOffres.StatutAppelOffres.PUBLIE.name(), PageRequest.of(0, 100)).getContent().stream()
                .map(appel -> {
                    String texte = normaliser(appel.getTitre() + " " + appel.getDescription() + " "
                            + (appel.getOrganismeNom() == null ? "" : appel.getOrganismeNom()));
                    long correspondances = motsCles.stream().filter(texte::contains).count();
                    BigDecimal score = motsCles.isEmpty() ? BigDecimal.ZERO
                            : BigDecimal.valueOf(correspondances).multiply(BigDecimal.valueOf(100))
                            .divide(BigDecimal.valueOf(motsCles.size()), 2, java.math.RoundingMode.HALF_UP);
                    return new DemandeClientDtos.RecommandationReponse("APPEL_OFFRES", appel.getId(), appel.getTitre(),
                            appel.getDescription(), score,
                            correspondances == 0 ? "Correspondance faible avec le secteur déclaré"
                                    : correspondances + " mot(s) du secteur correspondent à l'appel d'offres",
                            appel.getDateLimite());
                })
                .filter(recommandation -> recommandation.score().compareTo(BigDecimal.ZERO) > 0)
                .sorted(java.util.Comparator.comparing(DemandeClientDtos.RecommandationReponse::score).reversed())
                .limit(10).toList();
    }

    private ProfilEntreprise profil(Long utilisateurId) {
        return profilRepository.findByUtilisateurId(utilisateurId)
                .orElseThrow(() -> new RessourceNotFoundException("Profil entreprise"));
    }

    private String normaliser(String valeur) {
        if (valeur == null) return "";
        return Normalizer.normalize(valeur, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
