package bi.bss.backend.paiement.stripe;
import lombok.RequiredArgsConstructor;import org.springframework.http.MediaType;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/paiements/webhooks/stripe") @RequiredArgsConstructor
public class StripeWebhookController {private final StripeWebhookService service;@PostMapping(consumes=MediaType.APPLICATION_JSON_VALUE)public StripeWebhookService.WebhookResult webhook(@RequestBody String payload,@RequestHeader(value="Stripe-Signature",required=false)String signature){return service.handle(payload,signature);}}
