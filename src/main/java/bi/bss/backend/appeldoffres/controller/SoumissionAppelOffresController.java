package bi.bss.backend.appeldoffres.controller;

import bi.bss.backend.appeldoffres.dto.SoumissionRequest;
import bi.bss.backend.appeldoffres.entity.SoumissionAppelOffres;
import bi.bss.backend.appeldoffres.service.SoumissionAppelOffresService;
import bi.bss.backend.securite.security.UtilisateurPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequiredArgsConstructor @PreAuthorize("isAuthenticated()")
public class SoumissionAppelOffresController {
    private final SoumissionAppelOffresService service;
    @PostMapping("/api/appels-offres/{appelId}/soumissions") @ResponseStatus(HttpStatus.CREATED)
    public SoumissionAppelOffres deposer(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long appelId, @Valid @RequestBody SoumissionRequest request) {
        return service.deposer(principal.getId(), appelId, request);
    }
    @GetMapping("/api/appels-offres/soumissions/moi")
    public List<SoumissionAppelOffres> mesSoumissions(@AuthenticationPrincipal UtilisateurPrincipal principal) { return service.mesSoumissions(principal.getId()); }
    @GetMapping("/api/appels-offres/{appelId}/soumissions")
    public List<SoumissionAppelOffres> recus(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long appelId) { return service.recus(principal.getId(), appelId); }
    @PatchMapping("/api/appels-offres/soumissions/{id}/statut")
    public SoumissionAppelOffres traiter(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id, @RequestParam String statut) { return service.traiter(principal.getId(), id, statut); }
}
