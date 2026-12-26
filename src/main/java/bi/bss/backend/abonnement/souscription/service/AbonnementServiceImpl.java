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
    @Transactional(readOnly = true)
    public java.util.List<AbonnementService.AlerteExpiration> alertesExpiration(Long utilisateurId, int dansLesJours) {
        if (dansLesJours < 0 || dansLesJours > 365) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dansLesJours doit être entre 0 et 365");
        }
        Instant maintenant = Instant.now();
        Instant limite = maintenant.plus(dansLesJours, ChronoUnit.DAYS);
        return souscriptionRepository.findByUtilisateurIdOrderByDateCreationDesc(utilisateurId).stream()
                .filter(s -> Souscription.StatutSouscription.ACTIVE.name().equals(s.getStatut()))
                .filter(s -> s.getDateFin() != null && !s.getDateFin().isBefore(maintenant)
                        && !s.getDateFin().isAfter(limite))
                .map(s -> new AbonnementService.AlerteExpiration(s.getId(),
                        s.getFormule() == null ? null : s.getFormule().getLibelle(), s.getDateFin(),
                        ChronoUnit.DAYS.between(maintenant, s.getDateFin())))
                .toList();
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

    @Override
    @Transactional(readOnly = true)
    public java.util.List<Souscription> listerAdmin(String statut) {
        if (statut == null || statut.isBlank()) {
            return souscriptionRepository.findAll(org.springframework.data.domain.Sort.by(
                    org.springframework.data.domain.Sort.Direction.DESC, "dateCreation"));
        }
        String s = statut.trim().toUpperCase();
        try {
            Souscription.StatutSouscription.valueOf(s);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Statut invalide");
        }
        return souscriptionRepository.findByStatutOrderByDateCreationDesc(s);
    }

    @Override
    public Souscription changerStatutAdmin(Long souscriptionId, String statut) {
        Souscription s = souscriptionRepository.findById(souscriptionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Souscription introuvable"));
        String cible;
        try {
            cible = Souscription.StatutSouscription.valueOf(statut.trim().toUpperCase()).name();
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Statut invalide");
        }
        s.setStatut(cible);
        if (Souscription.StatutSouscription.ACTIVE.name().equals(cible)) {
            Instant now = Instant.now();
            Integer duree = s.getFormule() != null ? s.getFormule().getDureeJours() : null;
            if (s.getDateDebut() == null) s.setDateDebut(now);
            s.setDateFin((duree != null ? s.getDateDebut().plus(duree, ChronoUnit.DAYS) : s.getDateDebut().plus(30, ChronoUnit.DAYS)));
        } else if (Souscription.StatutSouscription.EXPIREE.name().equals(cible) || Souscription.StatutSouscription.ANNULEE.name().equals(cible)) {
            if (s.getDateFin() == null) s.setDateFin(Instant.now());
        } else if (Souscription.StatutSouscription.EN_ATTENTE.name().equals(cible)) {
            s.setDateDebut(null);
            s.setDateFin(null);
        }
        return souscriptionRepository.save(s);
    }
}
