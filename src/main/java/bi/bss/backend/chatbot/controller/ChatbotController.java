package bi.bss.backend.chatbot.controller;
import bi.bss.backend.chatbot.service.ChatbotService; import bi.bss.backend.securite.security.UtilisateurPrincipal; import jakarta.validation.Valid; import jakarta.validation.constraints.NotBlank; import lombok.RequiredArgsConstructor; import org.springframework.http.HttpStatus; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/chatbot") @RequiredArgsConstructor @PreAuthorize("hasRole('CITOYEN')")
public class ChatbotController {
 private final ChatbotService service; public record MessageRequest(Long conversationId,@NotBlank String question,String langue){}
 @PostMapping("/messages") public ChatbotService.ChatResponse demander(@AuthenticationPrincipal UtilisateurPrincipal p,@Valid @RequestBody MessageRequest r){return service.demander(p.getId(),new ChatbotService.ChatRequest(r.conversationId(),r.question(),r.langue()));}
 @GetMapping("/conversations") public List<ChatbotService.ConversationDto> conversations(@AuthenticationPrincipal UtilisateurPrincipal p){return service.conversations(p.getId());}
 @GetMapping("/conversations/{id}") public ChatbotService.ConversationDto conversation(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id){return service.conversation(p.getId(),id);}
 @GetMapping("/conversations/{id}/messages") public List<ChatbotService.MessageDto> messages(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id){return service.messages(p.getId(),id);}
 @DeleteMapping("/conversations/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void supprimer(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id){service.supprimerConversation(p.getId(),id);}
}
