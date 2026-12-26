package bi.bss.backend.entreprise.controller;

import bi.bss.backend.entreprise.dto.request.AjouterActiviteEntrepriseRequest;
import bi.bss.backend.entreprise.dto.request.AjouterSpecialiteEntrepriseRequest;
import bi.bss.backend.entreprise.dto.request.AjouterZoneInterventionRequest;
import bi.bss.backend.entreprise.dto.request.CreerOuMettreAJourEntrepriseRequest;
import bi.bss.backend.entreprise.dto.response.ActiviteEntrepriseResponse;
import bi.bss.backend.entreprise.dto.response.EntrepriseResponse;
import bi.bss.backend.entreprise.dto.response.SpecialiteEntrepriseResponse;
import bi.bss.backend.entreprise.dto.response.ZoneInterventionResponse;
import bi.bss.backend.entreprise.service.EntrepriseService;
import bi.bss.backend.securite.security.UtilisateurPrincipal;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Entreprises", description = "Gestion des entreprises.")
@RestController("entrepriseGestionController")
@RequestMapping("/api/entreprises")
@RequiredArgsConstructor
public class EntrepriseController {

    private final EntrepriseService entrepriseService;

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('ENTREPRISE', 'SUPER_ADMINISTRATEUR')")
    public EntrepriseResponse monProfil(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return entrepriseService.monProfil(principal.getId());
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public EntrepriseResponse creerOuMettreAJour(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @Valid @RequestBody CreerOuMettreAJourEntrepriseRequest request
    ) {
        return entrepriseService.creerOuMettreAJour(principal.getId(), request);
    }

    @GetMapping("/me/activites")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public List<ActiviteEntrepriseResponse> listerActivites(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return entrepriseService.listerActivites(principal.getId());
    }

    @PostMapping("/me/activites")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ENTREPRISE')")
    public ActiviteEntrepriseResponse ajouterActivite(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @Valid @RequestBody AjouterActiviteEntrepriseRequest request
    ) {
        return entrepriseService.ajouterActivite(principal.getId(), request);
    }

    @DeleteMapping("/me/activites/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ENTREPRISE')")
    public void supprimerActivite(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable("id") Long id) {
        entrepriseService.supprimerActivite(principal.getId(), id);
    }

    @GetMapping("/me/specialites")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public List<SpecialiteEntrepriseResponse> listerSpecialites(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return entrepriseService.listerSpecialites(principal.getId());
    }

    @PostMapping("/me/specialites")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ENTREPRISE')")
    public SpecialiteEntrepriseResponse ajouterSpecialite(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @Valid @RequestBody AjouterSpecialiteEntrepriseRequest request
    ) {
        return entrepriseService.ajouterSpecialite(principal.getId(), request);
    }

    @DeleteMapping("/me/specialites/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ENTREPRISE')")
    public void supprimerSpecialite(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable("id") Long id) {
        entrepriseService.supprimerSpecialite(principal.getId(), id);
    }

    @GetMapping("/me/zones-intervention")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public List<ZoneInterventionResponse> listerZonesIntervention(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return entrepriseService.listerZonesIntervention(principal.getId());
    }

    @PostMapping("/me/zones-intervention")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ENTREPRISE')")
    public ZoneInterventionResponse ajouterZoneIntervention(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @Valid @RequestBody AjouterZoneInterventionRequest request
    ) {
        return entrepriseService.ajouterZoneIntervention(principal.getId(), request);
    }

    @PutMapping("/me/zones-intervention/{id}")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public ZoneInterventionResponse mettreAJourZoneIntervention(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @PathVariable("id") Long id,
            @Valid @RequestBody AjouterZoneInterventionRequest request
    ) {
        return entrepriseService.mettreAJourZoneIntervention(principal.getId(), id, request);
    }

    @DeleteMapping("/me/zones-intervention/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ENTREPRISE')")
    public void supprimerZoneIntervention(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable("id") Long id) {
        entrepriseService.supprimerZoneIntervention(principal.getId(), id);
    }

    @GetMapping("/me/justificatifs")
    @PreAuthorize("hasAnyRole('ENTREPRISE', 'SUPER_ADMINISTRATEUR')")
    public List<bi.bss.backend.entreprise.dto.response.DocumentEntrepriseResponse> listerJustificatifs(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return entrepriseService.listerJustificatifs(principal.getId());
    }

    @PostMapping("/me/justificatifs")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ENTREPRISE')")
    public bi.bss.backend.entreprise.dto.response.DocumentEntrepriseResponse ajouterJustificatif(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @RequestParam("documentId") Long documentId,
            @RequestParam(value = "typeJustificatif", required = false) String typeJustificatif
    ) {
        return entrepriseService.ajouterJustificatif(principal.getId(), documentId, typeJustificatif);
    }

    @DeleteMapping("/me/justificatifs/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ENTREPRISE')")
    public void supprimerJustificatif(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable("id") Long id) {
        entrepriseService.supprimerJustificatif(principal.getId(), id);
    }
}
