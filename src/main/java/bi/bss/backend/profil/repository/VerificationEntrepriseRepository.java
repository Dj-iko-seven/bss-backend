package bi.bss.backend.profil.repository;

import bi.bss.backend.profil.entity.VerificationEntreprise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VerificationEntrepriseRepository extends JpaRepository<VerificationEntreprise, Long> {

    List<VerificationEntreprise> findByProfilEntrepriseIdOrderByDateVerificationAsc(Long profilEntrepriseId);
}
