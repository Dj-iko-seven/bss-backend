package bi.bss.backend.messagerie.repository;
import bi.bss.backend.messagerie.entity.MessageConversation; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface MessageConversationRepository extends JpaRepository<MessageConversation,Long> { List<MessageConversation> findByConversationIdOrderByDateCreationAsc(Long conversationId); }
