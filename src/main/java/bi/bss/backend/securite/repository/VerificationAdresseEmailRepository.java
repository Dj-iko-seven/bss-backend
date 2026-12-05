package bi.bss.backend.securite.repository;

import bi.bss.backend.securite.entity.VerificationAdresseEmail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VerificationAdresseEmailRepository extends JpaRepository<VerificationAdresseEmail, Long> {

    Optional<VerificationAdresseEmail> findFirstByUtilisateurIdOrderByDateCreationDesc(Long utilisateurId);

    boolean existsByUtilisateurIdAndEstVerifieTrue(Long utilisateurId);
}
