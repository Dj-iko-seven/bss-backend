package bi.bss.backend.marche.moderation.repository;

import bi.bss.backend.marche.moderation.entity.DecisionModerationProduit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DecisionModerationProduitRepository extends JpaRepository<DecisionModerationProduit, Long> {
}
