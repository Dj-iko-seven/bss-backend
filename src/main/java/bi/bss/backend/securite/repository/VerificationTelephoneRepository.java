package bi.bss.backend.securite.repository;

import bi.bss.backend.securite.entity.VerificationTelephone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VerificationTelephoneRepository extends JpaRepository<VerificationTelephone, Long> {

    Optional<VerificationTelephone> findFirstByUtilisateurIdOrderByDateCreationDesc(Long utilisateurId);

    boolean existsByUtilisateurIdAndEstVerifieTrue(Long utilisateurId);
}
