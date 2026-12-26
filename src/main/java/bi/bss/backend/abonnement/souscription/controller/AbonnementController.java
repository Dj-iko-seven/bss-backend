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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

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

    @Operation(summary = "Souscrire a une formule (EN_ATTENTE)")
    @PostMapping("/souscrire/{formuleId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Souscription souscrire(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @PathVariable Long formuleId
    ) {
        return abonnementService.souscrire(principal.getId(), formuleId);
    }

    @Operation(summary = "Mon abonnement (actif ou dernier)")
    @GetMapping("/mon-abonnement")
    public Souscription monAbonnement(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return abonnementService.monAbonnement(principal.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucun abonnement"));
    }

    @Operation(summary = "Historique de mes abonnements")
    @GetMapping("/historique")
    public List<Souscription> historique(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return abonnementService.historique(principal.getId());
    }

    @Operation(summary = "Alertes des abonnements qui expirent bientôt")
    @GetMapping("/alertes-expiration")
    public List<AbonnementService.AlerteExpiration> alertesExpiration(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @RequestParam(defaultValue = "30") int dansLesJours) {
        return abonnementService.alertesExpiration(principal.getId(), dansLesJours);
    }

    public record ChangementStatutRequest(String statut) {}

    @Operation(summary = "Lister les souscriptions (admin)")
    @GetMapping("/admin/souscriptions")
    @PreAuthorize("hasRole('SUPER_ADMINISTRATEUR')")
    public List<Souscription> listerAdmin(@RequestParam(required = false) String statut) {
        return abonnementService.listerAdmin(statut);
    }

    @Operation(summary = "Changer le statut d'une souscription (admin)")
    @PatchMapping("/admin/souscriptions/{id}/statut")
    @PreAuthorize("hasRole('SUPER_ADMINISTRATEUR')")
    public Souscription changerStatut(@PathVariable Long id, @RequestBody ChangementStatutRequest request) {
        if (request == null || request.statut() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "statut requis");
        }
        return abonnementService.changerStatutAdmin(id, request.statut());
    }
}