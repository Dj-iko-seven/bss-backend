package bi.bss.backend.opportunite.rappel.controller;

import bi.bss.backend.opportunite.rappel.dto.RappelOpportuniteDtos;
import bi.bss.backend.opportunite.rappel.service.RappelOpportuniteService;
import bi.bss.backend.securite.security.UtilisateurPrincipal;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("rappelOpportuniteController")
@RequestMapping("/api/opportunites/rappels")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@Tag(name = "Opportunites - Rappels", description = "Rappels et favoris sur les opportunites.")
public class RappelOpportuniteController {

    private final RappelOpportuniteService service;

    @GetMapping
    public List<RappelOpportuniteDtos.RappelReponse> mesRappels(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return service.mesRappels(principal.getId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RappelOpportuniteDtos.RappelReponse creer(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @Valid @RequestBody RappelOpportuniteDtos.RappelRequete requete
    ) {
        return service.creerOuMettreAJour(principal.getId(), requete);
    }

    @PutMapping
    public RappelOpportuniteDtos.RappelReponse mettreAJour(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @Valid @RequestBody RappelOpportuniteDtos.RappelRequete requete
    ) {
        return service.creerOuMettreAJour(principal.getId(), requete);
    }

    @DeleteMapping("/{opportuniteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@AuthenticationPrincipal UtilisateurPrincipal principal,
                          @PathVariable Long opportuniteId) {
        service.supprimer(principal.getId(), opportuniteId);
    }
}
