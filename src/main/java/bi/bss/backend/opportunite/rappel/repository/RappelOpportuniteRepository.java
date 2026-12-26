package bi.bss.backend.opportunite.rappel.repository;

import bi.bss.backend.opportunite.rappel.entity.RappelOpportunite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RappelOpportuniteRepository extends JpaRepository<RappelOpportunite, Long> {
    List<RappelOpportunite> findByUtilisateurId(Long utilisateurId);
    Optional<RappelOpportunite> findByUtilisateurIdAndOpportuniteId(Long utilisateurId, Long opportuniteId);
    boolean existsByUtilisateurIdAndOpportuniteId(Long utilisateurId, Long opportuniteId);
}
