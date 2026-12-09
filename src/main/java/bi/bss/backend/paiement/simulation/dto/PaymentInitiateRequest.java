package bi.bss.backend.paiement.simulation.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PaymentInitiateRequest(
        @NotNull Long orderId,
        @NotBlank String phoneNumber,
        @NotNull @DecimalMin("1.00") BigDecimal amount
) {
}
