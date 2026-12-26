package bi.bss.backend.paiement.transaction.controller;

import bi.bss.backend.paiement.transaction.dto.InitierPaiementRequest;
import bi.bss.backend.paiement.transaction.entity.TransactionPaiement;
import bi.bss.backend.paiement.transaction.service.PaiementService;
import bi.bss.backend.securite.security.UtilisateurPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/paiements")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@Tag(name = "Paiements (Abonnements)", description = "Initiation/confirmation de paiements lies aux abonnements (flux interne).")
public class PaiementController {

    private final PaiementService service;

    @Operation(summary = "Initier un paiement d'abonnement")
    @PostMapping("/initier")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionPaiement initier(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @Valid @RequestBody InitierPaiementRequest request
    ) {
        return service.initier(principal.getId(), request);
    }

    @Operation(summary = "Confirmer SUCCESS (administration uniquement)", description = "Action de support legacy; Stripe est confirme uniquement par webhook signe.")
    @PostMapping("/{transactionId}/confirmer-succes")
    @PreAuthorize("hasRole('SUPER_ADMINISTRATEUR')")
    public TransactionPaiement confirmerSucces(
            @PathVariable Long transactionId,
            @RequestParam(required = false) String referenceProvider
    ) {
        return service.confirmerSucces(transactionId, referenceProvider);
    }

    @Operation(summary = "Historique des paiements de l'utilisateur connecte")
    @GetMapping("/historique")
    public List<TransactionPaiement> historique(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return service.historique(principal.getId());
    }

    @Operation(summary = "Mes paiements (alias historique)")
    @GetMapping("/me")
    public List<TransactionPaiement> mesPaiements(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return service.historique(principal.getId());
    }

    @GetMapping("/mes-paiements")
    public List<TransactionPaiement> mesPaiementsAlias(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return service.historique(principal.getId());
    }

    @GetMapping("/{transactionId}")
    public TransactionPaiement obtenir(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long transactionId) {
        return service.obtenir(principal.getId(), transactionId);
    }

    @Operation(summary = "Reçu texte d'un paiement")
    @GetMapping(value = "/{transactionId}/recu", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> recu(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long transactionId) {
        String body = service.recuTexte(principal.getId(), transactionId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"recu-paiement-" + transactionId + ".txt\"")
                .body(body);
    }

    @Operation(summary = "Liste admin des paiements")
    @GetMapping("/admin")
    @PreAuthorize("hasRole('SUPER_ADMINISTRATEUR')")
    public List<TransactionPaiement> listerAdmin() {
        return service.listerAdmin();
    }

    @Operation(summary = "Export CSV des paiements (admin)")
    @GetMapping(value = "/admin/export", produces = "text/csv")
    @PreAuthorize("hasRole('SUPER_ADMINISTRATEUR')")
    public ResponseEntity<byte[]> exporter() {
        byte[] body = service.exporterCsv().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"paiements.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(body);
    }
}
