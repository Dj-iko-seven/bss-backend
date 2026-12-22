package bi.bss.backend.verificationentreprise.controller;

import bi.bss.backend.securite.security.UtilisateurPrincipal;
import bi.bss.backend.verificationentreprise.dto.request.AttacherDocumentDemandeRequest;
import bi.bss.backend.verificationentreprise.dto.request.CreerDemandeVerificationRequest;
import bi.bss.backend.verificationentreprise.dto.request.DeciderDemandeVerificationRequest;
import bi.bss.backend.verificationentreprise.dto.response.DemandeVerificationResponse;
import bi.bss.backend.verificationentreprise.dto.response.HistoriqueDecisionResponse;
import bi.bss.backend.verificationentreprise.service.VerificationEntrepriseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Verification entreprises", description = "Workflow de verification des entreprises.")
@RestController
@RequestMapping("/api/verifications-entreprises")
@RequiredArgsConstructor
public class VerificationEntrepriseController {

    private final VerificationEntrepriseService verificationEntrepriseService;

    @PostMapping("/demandes")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ENTREPRISE')")
    public DemandeVerificationResponse creer(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @Valid @RequestBody(required = false) CreerDemandeVerificationRequest request
    ) {
        CreerDemandeVerificationRequest req = request != null ? request : new CreerDemandeVerificationRequest(null);
        return verificationEntrepriseService.creerDemande(principal.getId(), req);
    }

    @GetMapping("/demandes")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public List<DemandeVerificationResponse> mesDemandes(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return verificationEntrepriseService.mesDemandes(principal.getId());
    }

    @PostMapping("/demandes/{id}/documents")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public DemandeVerificationResponse attacherDocument(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @PathVariable("id") Long id,
            @Valid @RequestBody AttacherDocumentDemandeRequest request
    ) {
        return verificationEntrepriseService.attacherDocument(principal.getId(), id, request);
    }

    @GetMapping("/demandes/{id}/historique")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public List<HistoriqueDecisionResponse> historique(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @PathVariable("id") Long id
    ) {
        return verificationEntrepriseService.historique(principal.getId(), id);
    }

    @PostMapping("/demandes/{id}/decider")
    @PreAuthorize("hasAnyRole('SUPER_ADMINISTRATEUR', 'PUBLIC_AGENT')")
    public DemandeVerificationResponse decider(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @PathVariable("id") Long id,
            @Valid @RequestBody DeciderDemandeVerificationRequest request
    ) {
        return verificationEntrepriseService.decider(id, principal.getId(), request);
    }
}
