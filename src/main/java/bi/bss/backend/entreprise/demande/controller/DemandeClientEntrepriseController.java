package bi.bss.backend.entreprise.demande.controller;

import bi.bss.backend.entreprise.demande.dto.DemandeClientDtos;
import bi.bss.backend.entreprise.demande.service.DemandeClientEntrepriseService;
import bi.bss.backend.securite.security.UtilisateurPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demandes-clients")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class DemandeClientEntrepriseController {
    private final DemandeClientEntrepriseService service;

    @PostMapping("/entreprises/{entrepriseId}")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('CITOYEN','ENTREPRISE')")
    public DemandeClientDtos.DemandeReponse creer(@AuthenticationPrincipal UtilisateurPrincipal p,
                                                   @PathVariable Long entrepriseId,
                                                   @Valid @RequestBody DemandeClientDtos.CreerRequete requete) {
        return service.creer(p.getId(), entrepriseId, requete);
    }

    @GetMapping("/moi")
    @PreAuthorize("hasAnyRole('CITOYEN','ENTREPRISE')")
    public List<DemandeClientDtos.DemandeReponse> mesDemandes(@AuthenticationPrincipal UtilisateurPrincipal p) {
        return service.mesDemandesClient(p.getId());
    }

    @GetMapping("/entreprise/moi")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public List<DemandeClientDtos.DemandeReponse> demandesEntreprise(@AuthenticationPrincipal UtilisateurPrincipal p) {
        return service.demandesEntreprise(p.getId());
    }

    @PatchMapping("/entreprise/moi/{id}")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public DemandeClientDtos.DemandeReponse repondre(@AuthenticationPrincipal UtilisateurPrincipal p,
                                                      @PathVariable Long id,
                                                      @Valid @RequestBody DemandeClientDtos.ReponseRequete requete) {
        return service.repondre(p.getId(), id, requete);
    }
}
