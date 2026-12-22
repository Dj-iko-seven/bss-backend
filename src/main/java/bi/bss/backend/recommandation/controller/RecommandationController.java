package bi.bss.backend.recommandation.controller;

import bi.bss.backend.recommandation.entity.Recommandation;
import bi.bss.backend.recommandation.service.RecommandationService;
import bi.bss.backend.securite.security.UtilisateurPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Recommandations", description = "Recommandations utilisateurs.")
@RestController
@RequestMapping("/api/recommandations")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class RecommandationController {

    private final RecommandationService recommandationService;

    @GetMapping("/pour-moi")
    public List<Recommandation> pourMoi(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return recommandationService.pourMoi(principal.getId());
    }
}
