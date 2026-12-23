package bi.bss.backend.chatbot.repository;
import bi.bss.backend.chatbot.entity.ConnaissanceChatbot; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ConnaissanceChatbotRepository extends JpaRepository<ConnaissanceChatbot,Long>{List<ConnaissanceChatbot> findByInstitutionIdOrderByDateModificationDesc(Long institutionId);}
