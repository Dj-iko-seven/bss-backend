package bi.bss.backend.paiement.remboursement.controller;
import bi.bss.backend.paiement.remboursement.service.RemboursementService; import bi.bss.backend.securite.security.UtilisateurPrincipal;
import jakarta.validation.Valid; import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.NotNull; import jakarta.validation.constraints.Positive; import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.web.bind.annotation.*; import java.math.BigDecimal; import java.util.List;
@RestController @RequestMapping("/api/admin/remboursements") @RequiredArgsConstructor @PreAuthorize("hasRole('SUPER_ADMINISTRATEUR')")
public class AdminRemboursementController {
 private final RemboursementService service; public record CommentaireRequest(String commentaire){} public record ConfirmationRequest(@NotNull @Positive BigDecimal montant,@NotBlank String referenceVerifiee,@NotBlank String commentaire){}
 @GetMapping public List<RemboursementService.RemboursementDto> lister(){return service.listerAdmin();}
 @GetMapping("/{id}") public RemboursementService.RemboursementDto obtenir(@PathVariable Long id){return service.listerAdmin().stream().filter(r->r.id().equals(id)).findFirst().orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND,"Demande introuvable"));}
 @GetMapping("/{id}/historique") public List<RemboursementService.HistoriqueDto> historique(@PathVariable Long id){return service.historique(id);}
 @PostMapping("/{id}/examiner") public RemboursementService.RemboursementDto examiner(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id,@RequestBody CommentaireRequest r){return service.decider(p.getId(),id,"EN_VERIFICATION",r==null?null:r.commentaire());}
 @PostMapping("/{id}/approuver") public RemboursementService.RemboursementDto approuver(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id,@RequestBody(required=false) CommentaireRequest r){return service.decider(p.getId(),id,"APPROUVEE",r==null?null:r.commentaire());}
 @PostMapping("/{id}/rejeter") public RemboursementService.RemboursementDto rejeter(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id,@Valid @RequestBody CommentaireRequest r){return service.decider(p.getId(),id,"REJETEE",r.commentaire());}
 @PostMapping("/{id}/demander-complement") public RemboursementService.RemboursementDto completer(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id,@Valid @RequestBody CommentaireRequest r){return service.decider(p.getId(),id,"COMPLEMENT_REQUIS",r.commentaire());}
 @PostMapping("/{id}/executer") public RemboursementService.RemboursementDto executer(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id){return service.executer(p.getId(),id);}
 @PostMapping("/{id}/confirmer-manuellement") public RemboursementService.RemboursementDto confirmerManuellement(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id,@Valid @RequestBody ConfirmationRequest r){return service.confirmerManuellement(p.getId(),id,new RemboursementService.ConfirmationManuelle(r.montant(),r.referenceVerifiee(),r.commentaire()));}
}
