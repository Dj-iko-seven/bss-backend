package bi.bss.backend.paiement.simulation.dto;

public record PaymentStatusResponse(
        String reference,
        String status
) {
}
