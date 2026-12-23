package bi.bss.backend.paiement.remboursement.client;
import bi.bss.backend.paiement.stripe.StripeTestClient; import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Component; import java.math.BigDecimal;
@Component @RequiredArgsConstructor
public class StripeTestRefundProvider implements PaymentRefundProvider {
 private final StripeTestClient stripe;
 @Override public boolean available(){return stripe.configured();}
 @Override public boolean supports(String mode){return "STRIPE_TEST".equals(mode);}
 @Override public RefundResult execute(String paymentIntentOrReference,BigDecimal amount,String currency,String idempotencyKey){var result=stripe.refund(paymentIntentOrReference,amount,currency,idempotencyKey);String status=String.valueOf(result.get("status"));return new RefundResult(status,"succeeded".equalsIgnoreCase(status),String.valueOf(result.get("id")),"Stripe test refund status="+status);}
}
