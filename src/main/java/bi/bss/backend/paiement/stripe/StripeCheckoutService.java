package bi.bss.backend.paiement.stripe;
import bi.bss.backend.abonnement.souscription.repository.SouscriptionRepository; import bi.bss.backend.paiement.transaction.entity.TransactionPaiement; import bi.bss.backend.paiement.transaction.repository.TransactionPaiementRepository; import lombok.RequiredArgsConstructor; import org.springframework.beans.factory.annotation.Value; import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.web.server.ResponseStatusException; import java.util.UUID;
@Service @RequiredArgsConstructor @Transactional
public class StripeCheckoutService {
 private final SouscriptionRepository subscriptions; private final TransactionPaiementRepository transactions; private final StripeTestClient stripe;
 @Value("${bss.stripe.success-url:http://localhost:5173/paiement/succes?session_id={CHECKOUT_SESSION_ID}}") private String successUrl;
 @Value("${bss.stripe.cancel-url:http://localhost:5173/paiement/annule}") private String cancelUrl;
 public record Checkout(Long transactionId,String reference,String sessionId,String checkoutUrl,String mode,String mention){}
 public Checkout initier(Long userId,Long souscriptionId){var s=subscriptions.findById(souscriptionId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Souscription introuvable"));if(!s.getUtilisateur().getId().equals(userId))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Souscription non autorisee");if(!"EN_ATTENTE".equals(s.getStatut()))throw new ResponseStatusException(HttpStatus.CONFLICT,"La souscription n'est pas payable");
  var t=new TransactionPaiement();t.setUtilisateur(s.getUtilisateur());t.setSouscription(s);t.setMontant(s.getFormule().getPrixMensuel());t.setDevise(s.getFormule().getDevise());t.setPrestataire("STRIPE_TEST");t.setModePaiement("STRIPE_TEST");t.setStatut("PENDING");t.setReferenceInterne("BSS-STRIPE-"+UUID.randomUUID());t=transactions.save(t);
  var response=stripe.createCheckout(t.getMontant(),t.getDevise(),"Abonnement BSS - "+s.getFormule().getLibelle(),t.getReferenceInterne(),successUrl,cancelUrl,s.getUtilisateur().getAdresseEmail());
  String session=(String)response.get("id"),url=(String)response.get("url");if(session==null||url==null)throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Stripe n'a pas retourne de session Checkout");t.setStripeSessionId(session);transactions.save(t);return new Checkout(t.getId(),t.getReferenceInterne(),session,url,t.getModePaiement(),"PAIEMENT DE TEST — aucun transfert d'argent reel");
 }
}
