package bi.bss.backend.paiement.transaction.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record InitierPaiementRequest(
        @NotNull Long souscriptionId,
        @NotBlank String canal,
        @NotNull @DecimalMin("0.01") BigDecimal montant,
        String devise,
        String referenceExterne
    ) {
}
