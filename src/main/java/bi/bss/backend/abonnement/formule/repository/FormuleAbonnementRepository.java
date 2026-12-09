package bi.bss.backend.abonnement.formule.repository;

import bi.bss.backend.abonnement.formule.entity.FormuleAbonnement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FormuleAbonnementRepository extends JpaRepository<FormuleAbonnement, Long> {
    Optional<FormuleAbonnement> findByCode(String code);

    List<FormuleAbonnement> findByActifTrue();
}
