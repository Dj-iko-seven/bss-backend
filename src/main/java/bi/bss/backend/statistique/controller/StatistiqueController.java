package bi.bss.backend.statistique.controller;

import bi.bss.backend.statistique.dto.TableauDeBordResponse;
import bi.bss.backend.statistique.dto.TableauDeBordInstitutionResponse;
import bi.bss.backend.statistique.service.StatistiqueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistiques")
@RequiredArgsConstructor
@Tag(name = "Statistiques", description = "Tableaux de bord (rôles admin).")
public class StatistiqueController {

    private final StatistiqueService statistiqueService;

    @Operation(summary = "Tableau de bord (super administrateur / agent public)")
    @GetMapping("/tableau-de-bord")
    @PreAuthorize("hasAnyRole('SUPER_ADMINISTRATEUR', 'PUBLIC_AGENT')")
    public TableauDeBordResponse tableauDeBord() {
        return statistiqueService.tableauDeBord();
    }

    @Operation(summary = "Tableau de bord limité à l'institution de l'agent public connecté")
    @GetMapping("/tableau-de-bord/institution")
    @PreAuthorize("hasRole('PUBLIC_AGENT')")
    public TableauDeBordInstitutionResponse tableauDeBordInstitution() {
        return statistiqueService.tableauDeBordInstitution();
    }
}
