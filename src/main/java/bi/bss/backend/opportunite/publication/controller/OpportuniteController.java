package bi.bss.backend.opportunite.publication.controller;

import bi.bss.backend.opportunite.publication.dto.CreerOpportuniteRequest;
import bi.bss.backend.opportunite.publication.dto.OpportuniteResponse;
import bi.bss.backend.opportunite.publication.service.OpportuniteService;
import bi.bss.backend.securite.security.UtilisateurPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping("/api/opportunites")
@RequiredArgsConstructor
@Tag(name = "Opportunites", description = "Publication et consultation d'opportunites.")
public class OpportuniteController {

    private final OpportuniteService opportuniteService;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public Page<OpportuniteResponse> mesOpportunites(@AuthenticationPrincipal UtilisateurPrincipal principal, Pageable pageable) {
        return opportuniteService.mesOpportunites(principal.getId(), pageable);
    }

    @Operation(summary = "Lister opportunites publiees")
    @GetMapping
    public Page<OpportuniteResponse> lister(Pageable pageable) {
        return opportuniteService.listerPubliees(pageable);
    }

    @Operation(summary = "Detail opportunite")
    @GetMapping("/{id}")
    public OpportuniteResponse obtenir(@PathVariable Long id) {
        return opportuniteService.obtenir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("isAuthenticated()")
    public OpportuniteResponse creer(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @Valid @RequestBody CreerOpportuniteRequest request
    ) {
        return opportuniteService.creer(principal.getId(), request);
    }

    @PostMapping("/{id}/publier")
    @PreAuthorize("isAuthenticated()")
    public OpportuniteResponse publier(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @PathVariable Long id
    ) {
        return opportuniteService.publier(principal.getId(), id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public OpportuniteResponse modifier(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id,
                                        @Valid @RequestBody CreerOpportuniteRequest request) {
        return opportuniteService.modifier(principal.getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id) {
        opportuniteService.supprimer(principal.getId(), id);
    }
}
