package bi.bss.backend.paiement.simulation.gateway;

import java.math.BigDecimal;

public interface MobileMoneyGateway {
    InitiationResult initierPaiement(String phoneNumber, BigDecimal amount, Long orderId);

    String verifierStatut(String reference);

    record InitiationResult(String reference, String provider, String ussdCode, String status) {
    }
}
