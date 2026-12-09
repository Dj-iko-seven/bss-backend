package bi.bss.backend.opportunite.categorie.repository;

import bi.bss.backend.opportunite.categorie.entity.CategorieOpportunite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategorieOpportuniteRepository extends JpaRepository<CategorieOpportunite, Long> {
    List<CategorieOpportunite> findByActifTrueOrderByLibelleAsc();
}
