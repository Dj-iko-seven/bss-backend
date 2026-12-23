package bi.bss.backend;

import bi.bss.backend.paiement.stripe.StripeTestClient;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;

class StripeTestClientAmountTest {
    @Test void bifUsesZeroDecimalMinorUnits() {
        assertEquals(new BigDecimal("5000"), StripeTestClient.stripeMinorUnits(new BigDecimal("5000.00"), "BIF"));
        assertEquals(new BigDecimal("5000"), StripeTestClient.fromStripeMinorUnits(5000, "BIF"));
    }
    @Test void twoDecimalCurrenciesUseHundredMinorUnits() {
        assertEquals(new BigDecimal("1050"), StripeTestClient.stripeMinorUnits(new BigDecimal("10.50"), "USD"));
        assertEquals(new BigDecimal("10.50"), StripeTestClient.fromStripeMinorUnits(1050, "USD"));
    }
}
