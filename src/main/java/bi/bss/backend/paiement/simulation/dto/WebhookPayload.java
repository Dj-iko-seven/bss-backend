package bi.bss.backend.paiement.simulation.dto;

import jakarta.validation.constraints.NotBlank;

public record WebhookPayload(
        @NotBlank String reference,
        @NotBlank String status
) {
}
