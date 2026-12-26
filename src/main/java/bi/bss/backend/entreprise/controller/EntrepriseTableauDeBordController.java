package bi.bss.backend.entreprise.controller;

import bi.bss.backend.entreprise.demande.dto.DemandeClientDtos;
import bi.bss.backend.entreprise.service.EntrepriseTableauDeBordService;
import bi.bss.backend.securite.security.UtilisateurPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/entreprises/me")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ENTREPRISE')")
public class EntrepriseTableauDeBordController {
    private final EntrepriseTableauDeBordService service;

    @GetMapping("/tableau-de-bord")
    public DemandeClientDtos.TableauDeBordReponse tableauDeBord(@AuthenticationPrincipal UtilisateurPrincipal p) {
        return service.tableauDeBord(p.getId());
    }

    @GetMapping("/recommandations")
    public List<DemandeClientDtos.RecommandationReponse> recommandations(@AuthenticationPrincipal UtilisateurPrincipal p) {
        return service.recommandations(p.getId());
    }
}
