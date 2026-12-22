package bi.bss.backend.marche.signalement.controller;

import bi.bss.backend.marche.signalement.dto.CreerSignalementRequest;
import bi.bss.backend.marche.signalement.entity.SignalementProduit;
import bi.bss.backend.marche.signalement.service.SignalementService;
import bi.bss.backend.securite.security.UtilisateurPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Marche - Signalements", description = "Signalements sur le marche.")
@RestController
@RequestMapping("/api/marche/produits/{produitId}/signalements")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class SignalementController {

    private final SignalementService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SignalementProduit creer(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @PathVariable Long produitId,
            @Valid @RequestBody CreerSignalementRequest request
    ) {
        return service.creer(principal.getId(), produitId, request);
    }
}
