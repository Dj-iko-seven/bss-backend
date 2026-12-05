package bi.bss.backend.audit.service;

import bi.bss.backend.audit.dto.AuditDtos;
import bi.bss.backend.audit.entity.EvenementAudit;
import bi.bss.backend.audit.entity.EvenementSecurite;
import bi.bss.backend.audit.entity.JournalActivite;
import bi.bss.backend.audit.repository.EvenementAuditRepository;
import bi.bss.backend.audit.repository.EvenementSecuriteRepository;
import bi.bss.backend.audit.repository.JournalActiviteRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditConsultationService {

    private final JournalActiviteRepository journalRepository;
    private final EvenementAuditRepository evenementAuditRepository;
    private final EvenementSecuriteRepository evenementSecuriteRepository;

    public AuditConsultationService(JournalActiviteRepository journalRepository,
                                    EvenementAuditRepository evenementAuditRepository,
                                    EvenementSecuriteRepository evenementSecuriteRepository) {
        this.journalRepository = journalRepository;
        this.evenementAuditRepository = evenementAuditRepository;
        this.evenementSecuriteRepository = evenementSecuriteRepository;
    }

    @Transactional(readOnly = true)
    public List<AuditDtos.JournalReponse> listerJournaux() {
        return journalRepository.findAll(Sort.by(Sort.Direction.DESC, "dateAction")).stream()
                .map(this::mapperJournal).toList();
    }

    @Transactional(readOnly = true)
    public List<AuditDtos.JournalReponse> listerJournauxUtilisateur(Long utilisateurId) {
        return journalRepository.findByUtilisateurIdOrderByDateActionDesc(utilisateurId).stream()
                .map(this::mapperJournal).toList();
    }

    @Transactional(readOnly = true)
    public List<AuditDtos.EvenementAuditReponse> listerEvenementsAudit() {
        return evenementAuditRepository.findAll(Sort.by(Sort.Direction.DESC, "dateEvenement")).stream()
                .map(this::mapperEvenementAudit).toList();
    }

    @Transactional(readOnly = true)
    public List<AuditDtos.EvenementSecuriteReponse> listerEvenementsSecurite() {
        return evenementSecuriteRepository.findAll(Sort.by(Sort.Direction.DESC, "dateEvenement")).stream()
                .map(this::mapperEvenementSecurite).toList();
    }

    private AuditDtos.JournalReponse mapperJournal(JournalActivite journal) {
        return new AuditDtos.JournalReponse(journal.getId(),
                journal.getUtilisateur() == null ? null : journal.getUtilisateur().getId(),
                journal.getUtilisateur() == null ? null : journal.getUtilisateur().getAdresseEmail(),
                journal.getRole() == null ? null : journal.getRole().getCode(),
                journal.getAction(), journal.getEntite(), journal.getEntiteId(), journal.getAdresseIp(),
                journal.getAppareil(), journal.getResultat(), journal.getDateAction());
    }

    private AuditDtos.EvenementAuditReponse mapperEvenementAudit(EvenementAudit evenement) {
        return new AuditDtos.EvenementAuditReponse(evenement.getId(),
                evenement.getUtilisateur() == null ? null : evenement.getUtilisateur().getId(),
                evenement.getTypeEvenement(), evenement.getEntite(), evenement.getEntiteId(),
                evenement.getDateEvenement());
    }

    private AuditDtos.EvenementSecuriteReponse mapperEvenementSecurite(EvenementSecurite evenement) {
        return new AuditDtos.EvenementSecuriteReponse(evenement.getId(),
                evenement.getUtilisateur() == null ? null : evenement.getUtilisateur().getId(),
                evenement.getTypeEvenement(), evenement.getNiveauGravite(), evenement.getAdresseIp(),
                evenement.getAppareil(), evenement.getDetail(), evenement.getDateEvenement());
    }
}
