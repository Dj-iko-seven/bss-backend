package bi.bss.backend.marche.categorie.repository;

import bi.bss.backend.marche.categorie.entity.CategorieProduit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategorieProduitRepository extends JpaRepository<CategorieProduit, Long> {
    Optional<CategorieProduit> findByCode(String code);

    List<CategorieProduit> findByActifTrueOrderByLibelleAsc();
}
