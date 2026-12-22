package bi.bss.backend.assistance.controller;

import bi.bss.backend.assistance.dto.AssistanceDtos;
import bi.bss.backend.assistance.service.AssistanceService;
import bi.bss.backend.common.dto.MessageResponse;
import bi.bss.backend.enums.StatutAssistance;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Assistance", description = "Demandes d'assistance citoyen/entreprise.")
@RestController
@RequestMapping("/api/assistance")
public class AssistanceController {

    private static final String GESTION =
            "hasRole('SUPER_ADMINISTRATEUR') or hasAnyAuthority('ASSISTANCE_REPONDRE','PUBLIC_AGENT_VALIDER','UTILISATEUR_MODIFIER')";

    private final AssistanceService assistanceService;

    public AssistanceController(AssistanceService assistanceService) {
        this.assistanceService = assistanceService;
    }

    @PostMapping("/demandes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AssistanceDtos.DemandeReponse> creer(
            @Valid @RequestBody AssistanceDtos.DemandeRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assistanceService.creer(requete));
    }

    @GetMapping("/demandes/moi")
    @PreAuthorize("isAuthenticated()")
    public List<AssistanceDtos.DemandeReponse> listerMesDemandes() {
        return assistanceService.listerMesDemandes();
    }

    @GetMapping("/demandes/moi/{id}")
    @PreAuthorize("isAuthenticated()")
    public AssistanceDtos.DetailDemandeReponse detailMoi(@PathVariable Long id) {
        return assistanceService.detailMoi(id);
    }

    @GetMapping("/demandes/moi/{id}/messages")
    @PreAuthorize("isAuthenticated()")
    public List<AssistanceDtos.MessageReponse> listerMesMessages(@PathVariable Long id) {
        return assistanceService.listerMessagesMoi(id);
    }

    @PostMapping("/demandes/moi/{id}/messages")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AssistanceDtos.MessageReponse> ajouterMonMessage(
            @PathVariable Long id, @Valid @RequestBody AssistanceDtos.MessageRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assistanceService.ajouterMessageMoi(id, requete));
    }

    @PostMapping("/demandes/moi/{id}/pieces-jointes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AssistanceDtos.PieceJointeReponse> ajouterMaPieceJointe(
            @PathVariable Long id, @Valid @RequestBody AssistanceDtos.PieceJointeRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assistanceService.ajouterPieceJointe(id, requete));
    }

    @DeleteMapping("/demandes/moi/{id}")
    @PreAuthorize("isAuthenticated()")
    public MessageResponse supprimerMoi(@PathVariable Long id) {
        assistanceService.supprimerMoi(id);
        return new MessageResponse("Demande d'assistance supprimee");
    }

    @GetMapping("/demandes")
    @PreAuthorize(GESTION)
    public List<AssistanceDtos.DemandeReponse> listerDemandes(
            @RequestParam(required = false) StatutAssistance statut,
            @RequestParam(required = false) Long institutionId) {
        return assistanceService.listerDemandes(statut, institutionId);
    }

    @GetMapping("/demandes/{id}")
    @PreAuthorize(GESTION)
    public AssistanceDtos.DetailDemandeReponse detailAdmin(@PathVariable Long id) {
        return assistanceService.detailAdmin(id);
    }

    @GetMapping("/demandes/{id}/messages")
    @PreAuthorize(GESTION)
    public List<AssistanceDtos.MessageReponse> listerMessagesAdmin(@PathVariable Long id) {
        return assistanceService.listerMessagesAdmin(id);
    }

    @PostMapping("/demandes/{id}/messages")
    @PreAuthorize(GESTION)
    public ResponseEntity<AssistanceDtos.MessageReponse> ajouterMessageAdmin(
            @PathVariable Long id, @Valid @RequestBody AssistanceDtos.MessageRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assistanceService.ajouterMessageAdmin(id, requete));
    }

    @GetMapping("/demandes/{id}/pieces-jointes")
    @PreAuthorize(GESTION)
    public List<AssistanceDtos.PieceJointeReponse> listerPiecesJointes(@PathVariable Long id) {
        return assistanceService.listerPiecesJointes(id);
    }

    @PostMapping("/demandes/{id}/pieces-jointes")
    @PreAuthorize(GESTION)
    public ResponseEntity<AssistanceDtos.PieceJointeReponse> ajouterPieceJointe(
            @PathVariable Long id, @Valid @RequestBody AssistanceDtos.PieceJointeRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assistanceService.ajouterPieceJointe(id, requete));
    }

    @GetMapping("/demandes/{id}/historique")
    @PreAuthorize(GESTION)
    public List<AssistanceDtos.HistoriqueReponse> listerHistorique(@PathVariable Long id) {
        return assistanceService.listerHistorique(id);
    }

    @PatchMapping("/demandes/{id}/statut")
    @PreAuthorize(GESTION)
    public AssistanceDtos.DemandeReponse changerStatut(
            @PathVariable Long id, @Valid @RequestBody AssistanceDtos.ChangementStatutRequete requete) {
        return assistanceService.changerStatut(id, requete);
    }

    @DeleteMapping("/demandes/{id}")
    @PreAuthorize(GESTION)
    public MessageResponse supprimerAdmin(@PathVariable Long id) {
        assistanceService.supprimerAdmin(id);
        return new MessageResponse("Demande d'assistance supprimee");
    }
}
