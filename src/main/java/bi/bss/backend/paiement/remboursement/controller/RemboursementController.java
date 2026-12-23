package bi.bss.backend.paiement.remboursement.controller;
import bi.bss.backend.paiement.remboursement.service.RemboursementService; import bi.bss.backend.securite.security.UtilisateurPrincipal;
import jakarta.validation.Valid; import jakarta.validation.constraints.NotNull; import jakarta.validation.constraints.Positive; import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor; import org.springframework.http.HttpStatus; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.web.bind.annotation.*; import java.math.BigDecimal; import java.util.List;
@RestController @RequestMapping("/api/remboursements") @RequiredArgsConstructor @PreAuthorize("isAuthenticated()")
public class RemboursementController {
 private final RemboursementService service;
 public record DemandeRequest(@NotNull Long paiementId,@NotNull @Positive BigDecimal montant,@NotBlank String motif,String description){}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public RemboursementService.RemboursementDto demander(@AuthenticationPrincipal UtilisateurPrincipal p,@Valid @RequestBody DemandeRequest r){return service.demander(p.getId(),new RemboursementService.Demande(r.paiementId(),r.montant(),r.motif(),r.description()));}
 @PostMapping("/demandes") @ResponseStatus(HttpStatus.CREATED) public RemboursementService.RemboursementDto demanderAlias(@AuthenticationPrincipal UtilisateurPrincipal p,@Valid @RequestBody DemandeRequest r){return service.demander(p.getId(),new RemboursementService.Demande(r.paiementId(),r.montant(),r.motif(),r.description()));}
 @GetMapping("/mes-demandes") public List<RemboursementService.RemboursementDto> mesDemandes(@AuthenticationPrincipal UtilisateurPrincipal p){return service.mesDemandes(p.getId());}
 @GetMapping("/paiements-eligibles") public List<RemboursementService.PaiementEligibleDto> eligibles(@AuthenticationPrincipal UtilisateurPrincipal p){return service.paiementsEligibles(p.getId());}
 @GetMapping("/{id}") public RemboursementService.RemboursementDto obtenir(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id){return service.obtenirVendeur(p.getId(),id);}
 @GetMapping("/{id}/historique") public List<RemboursementService.HistoriqueDto> historique(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id){service.obtenirVendeur(p.getId(),id);return service.historique(id);}
}
