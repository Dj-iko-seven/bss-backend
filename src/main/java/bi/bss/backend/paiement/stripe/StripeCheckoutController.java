package bi.bss.backend.paiement.stripe;
import bi.bss.backend.securite.security.UtilisateurPrincipal; import jakarta.validation.Valid; import jakarta.validation.constraints.NotNull; import lombok.RequiredArgsConstructor; import org.springframework.http.HttpStatus; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/paiements/stripe-test") @RequiredArgsConstructor @PreAuthorize("isAuthenticated()")
public class StripeCheckoutController {
 private final StripeCheckoutService service; public record CheckoutRequest(@NotNull Long souscriptionId){}
 @PostMapping("/checkout") @ResponseStatus(HttpStatus.CREATED) public StripeCheckoutService.Checkout initier(@AuthenticationPrincipal UtilisateurPrincipal p,@Valid @RequestBody CheckoutRequest r){return service.initier(p.getId(),r.souscriptionId());}
}
