package bi.bss.backend.messagerie.repository;
import bi.bss.backend.messagerie.entity.Conversation; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.Optional;
public interface ConversationRepository extends JpaRepository<Conversation,Long> {
 List<Conversation> findByParticipantAIdOrParticipantBId(Long a,Long b);
 Optional<Conversation> findByParticipantAIdAndParticipantBId(Long a,Long b);
 Optional<Conversation> findByIdAndParticipantAId(Long id,Long participantId);
 Optional<Conversation> findByIdAndParticipantBId(Long id,Long participantId);
}
