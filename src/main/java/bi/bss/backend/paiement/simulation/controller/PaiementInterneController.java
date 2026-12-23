package bi.bss.backend.paiement.simulation.controller;
import bi.bss.backend.paiement.simulation.service.PaiementInterneService; import bi.bss.backend.securite.security.UtilisateurPrincipal; import jakarta.validation.Valid; import jakarta.validation.constraints.NotNull; import lombok.RequiredArgsConstructor; import org.springframework.http.HttpStatus; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/paiements/simulation") @RequiredArgsConstructor @PreAuthorize("isAuthenticated()")
public class PaiementInterneController {
 private final PaiementInterneService service;public record Request(@NotNull Long souscriptionId,String resultat){}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public PaiementInterneService.Resultat simuler(@AuthenticationPrincipal UtilisateurPrincipal p,@Valid @RequestBody Request r){return service.simuler(p.getId(),new PaiementInterneService.Simulation(r.souscriptionId(),r.resultat()));}
}
