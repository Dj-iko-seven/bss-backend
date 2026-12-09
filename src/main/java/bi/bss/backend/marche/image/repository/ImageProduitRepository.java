package bi.bss.backend.marche.image.repository;

import bi.bss.backend.marche.image.entity.ImageProduit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ImageProduitRepository extends JpaRepository<ImageProduit, Long> {
    List<ImageProduit> findByProduitIdOrderByOrdreAsc(Long produitId);

    long countByProduitId(Long produitId);
}
