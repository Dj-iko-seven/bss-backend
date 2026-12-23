package bi.bss.backend.messagerie.service;
import bi.bss.backend.messagerie.entity.*; import bi.bss.backend.messagerie.repository.*; import bi.bss.backend.securite.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor; import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.web.server.ResponseStatusException;
import java.time.Instant; import java.util.List;
@Service @RequiredArgsConstructor @Transactional
public class MessagerieService {
 private final ConversationRepository conversations; private final MessageConversationRepository messages; private final UtilisateurRepository utilisateurs;
 public record ConversationDto(Long id,Long interlocuteurId,Instant dateCreation) {}
 public record MessageDto(Long id,Long conversationId,Long auteurId,String contenu,Instant dateCreation) {}
 public ConversationDto ouvrir(Long userId,Long autreId){ if(userId.equals(autreId))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Conversation avec soi-meme impossible");
  var other=utilisateurs.findById(autreId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Utilisateur introuvable"));
  Long a=Math.min(userId,autreId),b=Math.max(userId,autreId);
  var c=conversations.findByParticipantAIdAndParticipantBId(a,b).orElseGet(()->{var x=new Conversation();x.setParticipantA(utilisateurs.findById(a).orElseThrow());x.setParticipantB(utilisateurs.findById(b).orElseThrow());return conversations.save(x);}); return dto(c,userId); }
 @Transactional(readOnly=true) public List<ConversationDto> lister(Long userId){return conversations.findByParticipantAIdOrParticipantBId(userId,userId).stream().map(c->dto(c,userId)).toList();}
 @Transactional(readOnly=true) public List<MessageDto> messages(Long userId,Long id){require(id,userId);return messages.findByConversationIdOrderByDateCreationAsc(id).stream().map(this::dto).toList();}
 public MessageDto envoyer(Long userId,Long id,String contenu){var c=require(id,userId);var auteur=utilisateurs.findById(userId).orElseThrow();var m=new MessageConversation();m.setConversation(c);m.setAuteur(auteur);m.setContenu(contenu);return dto(messages.save(m));}
 private Conversation require(Long id,Long userId){return conversations.findByIdAndParticipantAId(id,userId).or(()->conversations.findByIdAndParticipantBId(id,userId)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Conversation introuvable"));}
 private static ConversationDto dto(Conversation c,Long uid){return new ConversationDto(c.getId(),c.getParticipantA().getId().equals(uid)?c.getParticipantB().getId():c.getParticipantA().getId(),c.getDateCreation());}
 private MessageDto dto(MessageConversation m){return new MessageDto(m.getId(),m.getConversation().getId(),m.getAuteur().getId(),m.getContenu(),m.getDateCreation());}
}
