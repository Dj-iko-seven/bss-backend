package bi.bss.backend.messagerie.controller;
import bi.bss.backend.messagerie.service.MessagerieService; import bi.bss.backend.securite.security.UtilisateurPrincipal;
import jakarta.validation.Valid; import jakarta.validation.constraints.NotBlank; import lombok.RequiredArgsConstructor; import org.springframework.http.HttpStatus; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/messagerie") @RequiredArgsConstructor @PreAuthorize("isAuthenticated()")
public class MessagerieController {
 private final MessagerieService service; public record OuvrirConversationRequest(Long interlocuteurId){} public record EnvoyerMessageRequest(@NotBlank String contenu){}
 @GetMapping("/conversations") public List<MessagerieService.ConversationDto> lister(@AuthenticationPrincipal UtilisateurPrincipal p){return service.lister(p.getId());}
 @PostMapping("/conversations") @ResponseStatus(HttpStatus.CREATED) public MessagerieService.ConversationDto ouvrir(@AuthenticationPrincipal UtilisateurPrincipal p,@RequestBody OuvrirConversationRequest r){return service.ouvrir(p.getId(),r.interlocuteurId());}
 @GetMapping("/conversations/{id}/messages") public List<MessagerieService.MessageDto> messages(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id){return service.messages(p.getId(),id);}
 @PostMapping("/conversations/{id}/messages") @ResponseStatus(HttpStatus.CREATED) public MessagerieService.MessageDto envoyer(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id,@Valid @RequestBody EnvoyerMessageRequest r){return service.envoyer(p.getId(),id,r.contenu());}
}
