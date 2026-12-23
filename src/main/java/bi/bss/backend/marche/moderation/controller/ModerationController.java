package bi.bss.backend.marche.moderation.controller;

import bi.bss.backend.marche.moderation.dto.DeciderModerationRequest;
import bi.bss.backend.marche.moderation.entity.DecisionModerationProduit;
import bi.bss.backend.marche.moderation.service.ModerationService;
import bi.bss.backend.marche.signalement.entity.SignalementProduit;
import bi.bss.backend.securite.security.UtilisateurPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import bi.bss.backend.marche.produit.dto.response.ProduitResponse;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Marche - Moderation", description = "Moderation du marche.")
@RestController
@RequestMapping("/api/marche/moderation")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMINISTRATEUR','PUBLIC_AGENT')")
public class ModerationController {

    private final ModerationService service;

    @GetMapping("/produits/en-attente")
    public Page<ProduitResponse> listerProduitsEnAttente(Pageable pageable) { return service.listerProduitsEnAttente(pageable); }

    @PostMapping("/produits/{id}/decider")
    public ProduitResponse deciderProduit(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id,
                                          @Valid @RequestBody DeciderModerationRequest request) {
        return service.deciderProduit(principal.getId(), id, request);
    }

    @GetMapping("/signalements")
    public List<SignalementProduit> lister(@RequestParam(required = false) String statut) {
        return service.listerSignalements(statut);
    }

    @PostMapping("/signalements/{id}/decider")
    public DecisionModerationProduit decider(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody DeciderModerationRequest request
    ) {
        return service.deciderSignalement(principal.getId(), id, request);
    }
}
