package bi.bss.backend.paiement.simulation.controller;

import bi.bss.backend.paiement.simulation.dto.WebhookPayload;
import bi.bss.backend.paiement.simulation.service.PaymentWebhookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks/payment")
@RequiredArgsConstructor
@Tag(name = "Webhooks Paiement", description = "Réception des callbacks de paiement (simulation). Idempotent.")
public class PaymentWebhookController {

    private final PaymentWebhookService service;

    @Operation(summary = "Webhook paiement", description = "Met à jour le statut de la transaction (SUCCESS/FAILED). Idempotent si déjà traité.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Webhook traité (ou ignoré si déjà finalisé)"),
            @ApiResponse(responseCode = "400", description = "Payload invalide"),
            @ApiResponse(responseCode = "404", description = "Transaction introuvable")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    public void webhook(@Valid @RequestBody WebhookPayload payload) {
        service.handleWebhook(payload);
    }
}
