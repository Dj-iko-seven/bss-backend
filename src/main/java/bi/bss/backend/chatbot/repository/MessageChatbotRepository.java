package bi.bss.backend.chatbot.repository;
import bi.bss.backend.chatbot.entity.MessageChatbot; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface MessageChatbotRepository extends JpaRepository<MessageChatbot,Long>{List<MessageChatbot> findByConversationIdOrderByDateEnvoiAsc(Long conversationId);}
