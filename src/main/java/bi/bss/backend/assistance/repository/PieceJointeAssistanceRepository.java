package bi.bss.backend.assistance.repository;

import bi.bss.backend.assistance.entity.PieceJointeAssistance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PieceJointeAssistanceRepository extends JpaRepository<PieceJointeAssistance, Long> {

    List<PieceJointeAssistance> findByDemandeId(Long demandeId);

    List<PieceJointeAssistance> findByMessageId(Long messageId);
}
