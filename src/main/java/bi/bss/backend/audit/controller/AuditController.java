package bi.bss.backend.audit.controller;

import bi.bss.backend.audit.dto.AuditDtos;
import bi.bss.backend.audit.service.AuditConsultationService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Audit", description = "Consultation des journaux d'audit.")
@RestController
@RequestMapping("/api/audit")
@PreAuthorize("hasRole('SUPER_ADMINISTRATEUR') or hasAnyAuthority('AUDIT_CONSULTER','UTILISATEUR_CONSULTER')")
public class AuditController {

    private final AuditConsultationService auditConsultationService;

    public AuditController(AuditConsultationService auditConsultationService) {
        this.auditConsultationService = auditConsultationService;
    }

    @GetMapping("/journaux")
    public List<AuditDtos.JournalReponse> listerJournaux(@RequestParam(required = false) Integer limite) {
        return auditConsultationService.listerJournaux(limite);
    }

    @GetMapping("/journaux/utilisateur/{id}")
    public List<AuditDtos.JournalReponse> listerJournauxUtilisateur(@PathVariable Long id,
                                                                     @RequestParam(required = false) Integer limite) {
        return auditConsultationService.listerJournauxUtilisateur(id, limite);
    }

    @GetMapping("/evenements")
    public List<AuditDtos.EvenementAuditReponse> listerEvenements(@RequestParam(required = false) Integer limite) {
        return auditConsultationService.listerEvenementsAudit(limite);
    }

    @GetMapping("/securite")
    public List<AuditDtos.EvenementSecuriteReponse> listerEvenementsSecurite(@RequestParam(required = false) Integer limite) {
        return auditConsultationService.listerEvenementsSecurite(limite);
    }
}
