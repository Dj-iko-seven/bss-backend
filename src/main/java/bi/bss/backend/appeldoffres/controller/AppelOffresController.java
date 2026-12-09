package bi.bss.backend.appeldoffres.controller;

import bi.bss.backend.appeldoffres.dto.AppelOffresResponse;
import bi.bss.backend.appeldoffres.dto.CreerAppelOffresRequest;
import bi.bss.backend.appeldoffres.service.AppelOffresService;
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

@RestController
@RequestMapping("/api/appels-offres")
@RequiredArgsConstructor
@Tag(name = "Appels d’offres", description = "Consultation/création/publication d’appels d’offres (selon règles métier).")
public class AppelOffresController {

    private final AppelOffresService service;

    @Operation(summary = "Lister appels d’offres publiés")
    @GetMapping
    public Page<AppelOffresResponse> lister(Pageable pageable) {
        return service.listerPublies(pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("isAuthenticated()")
    public AppelOffresResponse creer(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @Valid @RequestBody CreerAppelOffresRequest request
    ) {
        return service.creer(principal.getId(), request);
    }

    @PostMapping("/{id}/publier")
    @PreAuthorize("isAuthenticated()")
    public AppelOffresResponse publier(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @PathVariable Long id
    ) {
        return service.publier(principal.getId(), id);
    }
}
