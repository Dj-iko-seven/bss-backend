package bi.bss.backend.assistance.controller;

import bi.bss.backend.assistance.dto.AssistanceDtos;
import bi.bss.backend.assistance.service.AssistanceService;
import bi.bss.backend.enums.StatutAssistance;
import bi.bss.backend.securite.security.SecuriteUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/demandes-administratives")
@Tag(name = "Demandes administratives", description = "Demandes citoyen/institution (creation, suivi, traitement).")
public class DemandeAdministrativeController {

    private static final String GESTION =
            "hasRole('SUPER_ADMINISTRATEUR') or hasAnyAuthority('ASSISTANCE_REPONDRE','PUBLIC_AGENT_VALIDER','UTILISATEUR_MODIFIER')";

    private final AssistanceService assistanceService;

    public DemandeAdministrativeController(AssistanceService assistanceService) {
        this.assistanceService = assistanceService;
    }

    @Operation(summary = "Creer une demande administrative")
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AssistanceDtos.DemandeReponse> creer(@Valid @RequestBody AssistanceDtos.DemandeRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assistanceService.creer(requete));
    }

    @Operation(summary = "Lister les demandes administratives", description = "Retourne mes demandes, ou les demandes recues/filtrees pour un gestionnaire.")
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<AssistanceDtos.DemandeReponse> lister(
            @RequestParam(required = false) StatutAssistance statut,
            @RequestParam(required = false) Long institutionId) {
        boolean gestion = SecuriteUtils.aRole("SUPER_ADMINISTRATEUR")
                || SecuriteUtils.aAuthority("ASSISTANCE_REPONDRE")
                || SecuriteUtils.aAuthority("PUBLIC_AGENT_VALIDER")
                || SecuriteUtils.aAuthority("UTILISATEUR_MODIFIER");
        if (gestion) {
            return assistanceService.listerDemandes(statut, institutionId);
        }
        return assistanceService.listerMesDemandes();
    }

    @Operation(summary = "Detail d'une demande administrative")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public AssistanceDtos.DetailDemandeReponse detail(@PathVariable Long id) {
        boolean gestion = SecuriteUtils.aRole("SUPER_ADMINISTRATEUR")
                || SecuriteUtils.aAuthority("ASSISTANCE_REPONDRE")
                || SecuriteUtils.aAuthority("PUBLIC_AGENT_VALIDER")
                || SecuriteUtils.aAuthority("UTILISATEUR_MODIFIER");
        if (gestion) {
            return assistanceService.detailAdmin(id);
        }
        return assistanceService.detailMoi(id);
    }

    @Operation(summary = "Changer le statut d'une demande administrative (traitement/decision)")
    @PatchMapping("/{id}/statut")
    @PreAuthorize(GESTION)
    public AssistanceDtos.DemandeReponse changerStatut(
            @PathVariable Long id,
            @Valid @RequestBody AssistanceDtos.ChangementStatutRequete requete) {
        return assistanceService.changerStatut(id, requete);
    }
}