package bi.bss.backend.chatbot.repository;
import bi.bss.backend.chatbot.entity.ConversationChatbot; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.Optional;
public interface ConversationChatbotRepository extends JpaRepository<ConversationChatbot,Long>{List<ConversationChatbot> findByCitoyenIdOrderByDateDerniereActiviteDesc(Long userId);Optional<ConversationChatbot> findByIdAndCitoyenId(Long id,Long userId);}
