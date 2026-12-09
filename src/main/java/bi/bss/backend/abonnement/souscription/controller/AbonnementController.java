package bi.bss.backend.abonnement.souscription.controller;

import bi.bss.backend.abonnement.formule.entity.FormuleAbonnement;
import bi.bss.backend.abonnement.formule.repository.FormuleAbonnementRepository;
import bi.bss.backend.abonnement.souscription.entity.Souscription;
import bi.bss.backend.abonnement.souscription.service.AbonnementService;
import bi.bss.backend.securite.security.UtilisateurPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/abonnements")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@Tag(name = "Abonnements", description = "Formules et souscriptions (paiement ensuite).")
public class AbonnementController {

    private final AbonnementService abonnementService;
    private final FormuleAbonnementRepository formuleRepository;

    @Operation(summary = "Lister les formules actives")
    @GetMapping("/formules")
    public List<FormuleAbonnement> formules() {
        return formuleRepository.findByActifTrue();
    }

    @Operation(summary = "Souscrire à une formule (EN_ATTENTE)")
    @PostMapping("/souscrire/{formuleId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Souscription souscrire(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @PathVariable Long formuleId
    ) {
        return abonnementService.souscrire(principal.getId(), formuleId);
    }
}
