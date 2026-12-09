package bi.bss.backend.verificationentreprise.repository;

import bi.bss.backend.verificationentreprise.entity.HistoriqueDecisionVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoriqueDecisionVerificationRepository extends JpaRepository<HistoriqueDecisionVerification, Long> {
    List<HistoriqueDecisionVerification> findByDemandeIdOrderByDateDecisionDesc(Long demandeId);
}
