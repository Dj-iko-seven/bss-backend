package bi.bss.backend.recommandation.repository;

import bi.bss.backend.recommandation.entity.Recommandation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecommandationRepository extends JpaRepository<Recommandation, Long> {
    List<Recommandation> findByUtilisateurIdOrderByScoreDesc(Long utilisateurId);
}
