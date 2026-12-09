package bi.bss.backend.marche.signalement.repository;

import bi.bss.backend.marche.signalement.entity.SignalementProduit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SignalementProduitRepository extends JpaRepository<SignalementProduit, Long> {
    List<SignalementProduit> findByProduitId(Long produitId);
}
