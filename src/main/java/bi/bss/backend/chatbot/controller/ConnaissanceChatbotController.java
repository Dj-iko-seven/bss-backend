package bi.bss.backend.chatbot.controller;
import bi.bss.backend.chatbot.service.ChatbotService; import bi.bss.backend.securite.security.UtilisateurPrincipal; import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.http.HttpStatus; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/institution/chatbot") @RequiredArgsConstructor
public class ConnaissanceChatbotController {
 private final ChatbotService service;
 @PostMapping("/connaissances") @PreAuthorize("hasRole('PUBLIC_AGENT')") @ResponseStatus(HttpStatus.CREATED) public ChatbotService.KnowledgeDto creer(@AuthenticationPrincipal UtilisateurPrincipal p,@Valid @RequestBody ChatbotService.KnowledgeRequest r){return service.creer(p.getId(),r);}
 @GetMapping("/connaissances") @PreAuthorize("hasRole('PUBLIC_AGENT')") public List<ChatbotService.KnowledgeDto> lister(@AuthenticationPrincipal UtilisateurPrincipal p){return service.listerInstitution(p.getId());}
 @PutMapping("/connaissances/{id}") @PreAuthorize("hasRole('PUBLIC_AGENT')") public ChatbotService.KnowledgeDto modifier(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id,@Valid @RequestBody ChatbotService.KnowledgeRequest r){return service.modifier(p.getId(),id,r);}
 @PostMapping("/connaissances/{id}/soumettre") @PreAuthorize("hasRole('PUBLIC_AGENT')") public ChatbotService.KnowledgeDto soumettre(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id){return service.soumettre(p.getId(),id);}
 @GetMapping("/validations") @PreAuthorize("hasRole('PUBLIC_AGENT')") public List<ChatbotService.KnowledgeDto> validations(@AuthenticationPrincipal UtilisateurPrincipal p){return service.validations(p.getId());}
 @PostMapping("/connaissances/{id}/valider") @PreAuthorize("hasRole('PUBLIC_AGENT')") public ChatbotService.KnowledgeDto valider(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id){return service.decider(p.getId(),id,"VALIDER",null);}
 @PostMapping("/connaissances/{id}/rejeter") @PreAuthorize("hasRole('PUBLIC_AGENT')") public ChatbotService.KnowledgeDto rejeter(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id,@RequestParam String commentaire){return service.decider(p.getId(),id,"REJETER",commentaire);}
 @PostMapping("/connaissances/{id}/demander-correction") @PreAuthorize("hasRole('PUBLIC_AGENT')") public ChatbotService.KnowledgeDto corriger(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id,@RequestParam String commentaire){return service.decider(p.getId(),id,"CORRIGER",commentaire);}
}
