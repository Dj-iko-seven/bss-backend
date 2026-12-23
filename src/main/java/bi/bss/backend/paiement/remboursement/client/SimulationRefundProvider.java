package bi.bss.backend.paiement.remboursement.client;
import org.springframework.stereotype.Component; import java.math.BigDecimal; import java.util.UUID;
@Component
public class SimulationRefundProvider implements PaymentRefundProvider {
 @Override public boolean supports(String mode){return "SIMULATION".equals(mode);}
 @Override public RefundResult execute(String paymentReference,BigDecimal amount,String currency,String idempotencyKey){return new RefundResult("succeeded",true,"SIM-REFUND-"+UUID.nameUUIDFromBytes(idempotencyKey.getBytes()),"Remboursement interne simule; aucun transfert d'argent reel");}
}
