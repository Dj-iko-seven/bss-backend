package bi.bss.backend.verificationentreprise.repository;

import bi.bss.backend.verificationentreprise.entity.DocumentDemandeVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentDemandeVerificationRepository extends JpaRepository<DocumentDemandeVerification, Long> {
    List<DocumentDemandeVerification> findByDemandeId(Long demandeId);
}
