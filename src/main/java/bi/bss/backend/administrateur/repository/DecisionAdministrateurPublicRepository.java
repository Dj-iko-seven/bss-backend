package bi.bss.backend.administrateur.repository;

import bi.bss.backend.administrateur.entity.DecisionAdministrateurPublic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DecisionAdministrateurPublicRepository
        extends JpaRepository<DecisionAdministrateurPublic, Long> {

    List<DecisionAdministrateurPublic> findByDemandeIdOrderByDateDecisionAsc(Long demandeId);
}
