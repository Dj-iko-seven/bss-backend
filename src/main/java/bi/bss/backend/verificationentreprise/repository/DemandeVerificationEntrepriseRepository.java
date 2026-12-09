package bi.bss.backend.verificationentreprise.repository;

import bi.bss.backend.verificationentreprise.entity.DemandeVerificationEntreprise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DemandeVerificationEntrepriseRepository extends JpaRepository<DemandeVerificationEntreprise, Long> {
    List<DemandeVerificationEntreprise> findByProfilEntrepriseIdOrderByDateCreationDesc(Long profilEntrepriseId);

    Optional<DemandeVerificationEntreprise> findTopByProfilEntrepriseIdOrderByDateCreationDesc(Long profilEntrepriseId);
}
