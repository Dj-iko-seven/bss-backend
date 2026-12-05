package bi.bss.backend.audit.service;

import bi.bss.backend.audit.entity.EvenementAudit;
import bi.bss.backend.audit.entity.EvenementSecurite;
import bi.bss.backend.audit.entity.JournalActivite;
import bi.bss.backend.audit.repository.EvenementAuditRepository;
import bi.bss.backend.audit.repository.EvenementSecuriteRepository;
import bi.bss.backend.audit.repository.JournalActiviteRepository;
import bi.bss.backend.enums.CodeRole;
import bi.bss.backend.enums.NiveauGravite;
import bi.bss.backend.enums.ResultatOperation;
import bi.bss.backend.securite.entity.Role;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.RoleRepository;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

    private final JournalActiviteRepository journalRepository;
    private final EvenementAuditRepository evenementAuditRepository;
    private final EvenementSecuriteRepository evenementSecuriteRepository;
    private final RoleRepository roleRepository;
    private final UtilisateurRepository utilisateurRepository;

    public AuditService(JournalActiviteRepository journalRepository,
                        EvenementAuditRepository evenementAuditRepository,
                        EvenementSecuriteRepository evenementSecuriteRepository,
                        RoleRepository roleRepository,
                        UtilisateurRepository utilisateurRepository) {
        this.journalRepository = journalRepository;
        this.evenementAuditRepository = evenementAuditRepository;
        this.evenementSecuriteRepository = evenementSecuriteRepository;
        this.roleRepository = roleRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Transactional
    public void journaliser(Utilisateur utilisateur, CodeRole codeRole, String action, String entite,
                            Long entiteId, String adresseIp, String appareil, ResultatOperation resultat) {
        JournalActivite journal = new JournalActivite();
        journal.setUtilisateur(utilisateur);
        if (codeRole != null) {
            Role role = roleRepository.findByCode(codeRole).orElse(null);
            journal.setRole(role);
        }
        journal.setAction(action);
        journal.setEntite(entite);
        journal.setEntiteId(entiteId);
        journal.setAdresseIp(adresseIp);
        journal.setAppareil(appareil);
        journal.setResultat(resultat);
        journalRepository.save(journal);
    }

    @Transactional
    public void auditer(Utilisateur utilisateur, String typeEvenement, String entite, Long entiteId) {
        EvenementAudit evenement = new EvenementAudit();
        evenement.setUtilisateur(utilisateur);
        evenement.setTypeEvenement(typeEvenement);
        evenement.setEntite(entite);
        evenement.setEntiteId(entiteId);
        evenementAuditRepository.save(evenement);
    }

    @Transactional
    public void auditer(Long utilisateurId, String typeEvenement, String entite, Long entiteId) {
        Utilisateur utilisateur = utilisateurId == null ? null
                : utilisateurRepository.findById(utilisateurId).orElse(null);
        auditer(utilisateur, typeEvenement, entite, entiteId);
    }

    @Transactional
    public void securite(Utilisateur utilisateur, String typeEvenement, NiveauGravite gravite,
                         String adresseIp, String appareil, String detail) {
        EvenementSecurite evenement = new EvenementSecurite();
        evenement.setUtilisateur(utilisateur);
        evenement.setTypeEvenement(typeEvenement);
        evenement.setNiveauGravite(gravite);
        evenement.setAdresseIp(adresseIp);
        evenement.setAppareil(appareil);
        evenement.setDetail(detail);
        evenementSecuriteRepository.save(evenement);
    }
}
