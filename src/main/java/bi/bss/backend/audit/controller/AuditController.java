package bi.bss.backend.audit.controller;

import bi.bss.backend.audit.dto.AuditDtos;
import bi.bss.backend.audit.service.AuditConsultationService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@PreAuthorize("hasRole('SUPER_ADMINISTRATEUR') or hasAnyAuthority('AUDIT_CONSULTER','UTILISATEUR_CONSULTER')")
public class AuditController {

    private final AuditConsultationService auditConsultationService;

    public AuditController(AuditConsultationService auditConsultationService) {
        this.auditConsultationService = auditConsultationService;
    }

    @GetMapping("/journaux")
    public List<AuditDtos.JournalReponse> listerJournaux() {
        return auditConsultationService.listerJournaux();
    }

    @GetMapping("/journaux/utilisateur/{id}")
    public List<AuditDtos.JournalReponse> listerJournauxUtilisateur(@PathVariable Long id) {
        return auditConsultationService.listerJournauxUtilisateur(id);
    }

    @GetMapping("/evenements")
    public List<AuditDtos.EvenementAuditReponse> listerEvenements() {
        return auditConsultationService.listerEvenementsAudit();
    }

    @GetMapping("/securite")
    public List<AuditDtos.EvenementSecuriteReponse> listerEvenementsSecurite() {
        return auditConsultationService.listerEvenementsSecurite();
    }
}
