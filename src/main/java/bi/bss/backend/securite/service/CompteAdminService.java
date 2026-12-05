package bi.bss.backend.securite.service;

import bi.bss.backend.audit.service.AuditService;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.enums.StatutCompte;
import bi.bss.backend.securite.dto.AuthDtos;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class CompteAdminService {

    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurMapper utilisateurMapper;
    private final SessionService sessionService;
    private final AuditService auditService;

    public CompteAdminService(UtilisateurRepository utilisateurRepository,
                              UtilisateurMapper utilisateurMapper,
                              SessionService sessionService,
                              AuditService auditService) {
        this.utilisateurRepository = utilisateurRepository;
        this.utilisateurMapper = utilisateurMapper;
        this.sessionService = sessionService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<AuthDtos.UtilisateurReponse> lister(StatutCompte statut, String recherche) {
        String filtre = recherche == null ? null : recherche.toLowerCase().trim();
        return utilisateurRepository.findAll().stream()
                .filter(utilisateur -> !Boolean.TRUE.equals(utilisateur.getEstSupprime()))
                .filter(utilisateur -> statut == null || utilisateur.getStatutCompte() == statut)
                .filter(utilisateur -> filtre == null || filtre.isBlank()
                        || utilisateur.getAdresseEmail().toLowerCase().contains(filtre)
                        || (utilisateur.getTelephone() != null
                        && utilisateur.getTelephone().toLowerCase().contains(filtre)))
                .map(utilisateurMapper::versReponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AuthDtos.UtilisateurReponse consulter(Long id) {
        return utilisateurMapper.versReponse(charger(id));
    }

    @Transactional
    public AuthDtos.UtilisateurReponse changerStatut(Long id, StatutCompte statut) {
        Utilisateur utilisateur = charger(id);
        utilisateur.setStatutCompte(statut);
        utilisateurRepository.save(utilisateur);
        if (statut != StatutCompte.ACTIF) {
            sessionService.revoquerToutes(utilisateur.getId());
        }
        auditService.auditer(utilisateur, "CHANGEMENT_STATUT_COMPTE", "utilisateur", utilisateur.getId());
        return utilisateurMapper.versReponse(utilisateur);
    }

    @Transactional
    public void supprimer(Long id, Long administrateurId) {
        Utilisateur utilisateur = charger(id);
        utilisateur.setEstSupprime(true);
        utilisateur.setStatutCompte(StatutCompte.SUPPRIME);
        utilisateur.setDateSuppression(Instant.now());
        utilisateur.setSupprimePar(administrateurId);
        utilisateurRepository.save(utilisateur);
        sessionService.revoquerToutes(utilisateur.getId());
        auditService.auditer(utilisateur, "SUPPRESSION_COMPTE", "utilisateur", utilisateur.getId());
    }

    private Utilisateur charger(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Utilisateur", id));
    }
}
