package bi.bss.backend.paiement.remboursement.client;
import java.math.BigDecimal;
public interface PaymentRefundProvider {
 boolean supports(String providerCode);
 default boolean available() { return true; }
 RefundResult execute(String externalReference, BigDecimal amount, String currency, String idempotencyKey);
 record RefundResult(String status, boolean confirmed, String reference, String message) {}
}
