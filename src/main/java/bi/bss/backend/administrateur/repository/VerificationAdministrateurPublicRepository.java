package bi.bss.backend.administrateur.repository;

import bi.bss.backend.administrateur.entity.VerificationAdministrateurPublic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VerificationAdministrateurPublicRepository
        extends JpaRepository<VerificationAdministrateurPublic, Long> {

    List<VerificationAdministrateurPublic> findByDemandeIdOrderByDateVerificationAsc(Long demandeId);
}
