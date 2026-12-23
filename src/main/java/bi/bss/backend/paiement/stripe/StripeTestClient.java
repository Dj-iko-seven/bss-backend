package bi.bss.backend.paiement.stripe;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import tools.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.Map;

@Component @RequiredArgsConstructor
public class StripeTestClient {
 private final ObjectMapper mapper;
 private final RestClient client=RestClient.builder().baseUrl("https://api.stripe.com").build();
 @Value("${bss.stripe.secret-key:}") private String secretKey;
 public boolean configured(){return secretKey!=null&&secretKey.startsWith("sk_test_");}
 public Map<String,Object> createCheckout(BigDecimal amount,String currency,String title,String transactionRef,String successUrl,String cancelUrl,String email){
  var form=new LinkedMultiValueMap<String,String>();form.add("mode","payment");form.add("success_url",successUrl);form.add("cancel_url",cancelUrl);form.add("client_reference_id",transactionRef);
  form.add("line_items[0][price_data][currency]",currency.toLowerCase());form.add("line_items[0][price_data][unit_amount]",stripeMinorUnits(amount,currency).toPlainString());form.add("line_items[0][price_data][product_data][name]",title);form.add("line_items[0][quantity]","1");form.add("metadata[reference_interne]",transactionRef);form.add("payment_intent_data[metadata][reference_interne]",transactionRef);if(email!=null)form.add("customer_email",email);
  return post("/v1/checkout/sessions",form,"checkout-"+transactionRef);
 }
 public Map<String,Object> refund(String paymentIntent,BigDecimal amount,String currency,String idempotencyKey){var form=new LinkedMultiValueMap<String,String>();form.add("payment_intent",paymentIntent);form.add("amount",stripeMinorUnits(amount,currency).toPlainString());return post("/v1/refunds",form,idempotencyKey);}
 private Map<String,Object> post(String path,MultiValueMap<String,String> form,String idempotencyKey){
  if(secretKey==null||!secretKey.startsWith("sk_test_"))throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Clé Stripe test sk_test_ absente ou invalide");
  try{return client.post().uri(path).headers(h->{h.setBasicAuth(secretKey,"");if(idempotencyKey!=null)h.set("Idempotency-Key",idempotencyKey);}).contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form).retrieve().body(Map.class);}
  catch(org.springframework.web.client.RestClientResponseException e){throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Stripe a refuse la requete test ("+e.getStatusCode().value()+")");}
  catch(org.springframework.web.client.RestClientException e){throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Stripe test indisponible");}
 }
 public static BigDecimal stripeMinorUnits(BigDecimal amount,String currency){return "BIF".equalsIgnoreCase(currency)||"JPY".equalsIgnoreCase(currency)?amount.setScale(0,java.math.RoundingMode.UNNECESSARY):amount.movePointRight(2).setScale(0,java.math.RoundingMode.UNNECESSARY);}
 public static BigDecimal fromStripeMinorUnits(Number amount,String currency){BigDecimal n=new BigDecimal(amount.toString());return "BIF".equalsIgnoreCase(currency)||"JPY".equalsIgnoreCase(currency)?n:n.movePointLeft(2);}
}
