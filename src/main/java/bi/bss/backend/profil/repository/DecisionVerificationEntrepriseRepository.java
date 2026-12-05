package bi.bss.backend.profil.repository;

import bi.bss.backend.profil.entity.DecisionVerificationEntreprise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DecisionVerificationEntrepriseRepository
        extends JpaRepository<DecisionVerificationEntreprise, Long> {

    List<DecisionVerificationEntreprise> findByProfilEntrepriseIdOrderByDateDecisionAsc(Long profilEntrepriseId);
}
