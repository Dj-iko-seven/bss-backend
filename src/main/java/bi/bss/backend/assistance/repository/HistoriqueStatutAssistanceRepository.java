package bi.bss.backend.assistance.repository;

import bi.bss.backend.assistance.entity.HistoriqueStatutAssistance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoriqueStatutAssistanceRepository
        extends JpaRepository<HistoriqueStatutAssistance, Long> {

    List<HistoriqueStatutAssistance> findByDemandeIdOrderByDateChangementAsc(Long demandeId);
}
