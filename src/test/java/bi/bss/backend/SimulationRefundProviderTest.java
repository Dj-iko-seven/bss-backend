package bi.bss.backend;

import bi.bss.backend.paiement.remboursement.client.SimulationRefundProvider;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class SimulationRefundProviderTest {
    @Test void onlyMatchesInternalSimulationAndIsIdempotent() {
        var provider = new SimulationRefundProvider();
        assertTrue(provider.supports("SIMULATION"));
        assertFalse(provider.supports("STRIPE_TEST"));
        var a = provider.execute("BSS-SIM-1", new BigDecimal("10"), "BIF", "refund-1");
        var b = provider.execute("BSS-SIM-1", new BigDecimal("10"), "BIF", "refund-1");
        assertTrue(a.confirmed());
        assertEquals(a.reference(), b.reference());
        assertTrue(a.message().contains("aucun transfert d'argent reel"));
    }
}
