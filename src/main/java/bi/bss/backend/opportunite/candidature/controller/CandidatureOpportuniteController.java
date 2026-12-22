package bi.bss.backend.opportunite.candidature.controller;

import bi.bss.backend.opportunite.candidature.dto.CreerCandidatureRequest;
import bi.bss.backend.opportunite.candidature.entity.CandidatureOpportunite;
import bi.bss.backend.opportunite.candidature.service.CandidatureOpportuniteService;
import bi.bss.backend.securite.security.UtilisateurPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Opportunites - Candidatures", description = "Candidatures aux opportunites.")
@RestController
@RequestMapping("/api/opportunites/candidatures")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class CandidatureOpportuniteController {

    private final CandidatureOpportuniteService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CandidatureOpportunite postuler(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @Valid @RequestBody CreerCandidatureRequest request
    ) {
        return service.postuler(principal.getId(), request);
    }

    @GetMapping("/me")
    public List<CandidatureOpportunite> mesCandidatures(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return service.mesCandidatures(principal.getId());
    }
}
