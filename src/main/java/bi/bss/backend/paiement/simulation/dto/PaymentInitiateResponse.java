package bi.bss.backend.paiement.simulation.dto;

public record PaymentInitiateResponse(
        String reference,
        String provider,
        String ussdCode,
        String status
) {
}
