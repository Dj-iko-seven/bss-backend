package bi.bss.backend.abonnement.souscription.service;

import bi.bss.backend.abonnement.formule.entity.FormuleAbonnement;
import bi.bss.backend.abonnement.formule.repository.FormuleAbonnementRepository;
import bi.bss.backend.abonnement.souscription.entity.Souscription;
import bi.bss.backend.abonnement.souscription.repository.SouscriptionRepository;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class AbonnementServiceImpl implements AbonnementService {

    private final SouscriptionRepository souscriptionRepository;
    private final FormuleAbonnementRepository formuleRepository;
    private final UtilisateurRepository utilisateurRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<Souscription> souscriptionActivePourVendeur(Long utilisateurId) {
        Optional<Souscription> s = souscriptionRepository.findFirstByUtilisateurIdAndStatutOrderByDateFinDesc(
                utilisateurId, Souscription.StatutSouscription.ACTIVE.name());
        return s.filter(sub -> sub.getDateFin() == null || sub.getDateFin().isAfter(Instant.now()));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean peutPublierProduit(Long utilisateurId, long nombreProduitsPubliesActuels) {
        return souscriptionActivePourVendeur(utilisateurId)
                .map(sub -> {
                    Integer quota = sub.getFormule() != null ? sub.getFormule().getQuotaProduits() : null;
                    if (quota == null) {
                        return true; // illimite
                    }
                    return nombreProduitsPubliesActuels < quota;
                })
                .orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Souscription> monAbonnement(Long utilisateurId) {
        return souscriptionActivePourVendeur(utilisateurId)
                .or(() -> souscriptionRepository.findByUtilisateurIdOrderByDateCreationDesc(utilisateurId).stream().findFirst());
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<Souscription> historique(Long utilisateurId) {
        return souscriptionRepository.findByUtilisateurIdOrderByDateCreationDesc(utilisateurId);
    }

    @Override
    public Souscription souscrire(Long utilisateurId, Long formuleId) {
        Utilisateur u = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
        FormuleAbonnement f = formuleRepository.findById(formuleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Formule introuvable"));
        if (!Boolean.TRUE.equals(f.getActif())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formule inactive");
        }
        Souscription s = new Souscription();
        s.setUtilisateur(u);
        s.setFormule(f);
        s.setStatut(Souscription.StatutSouscription.EN_ATTENTE.name());
        return souscriptionRepository.save(s);
    }
}
