package bi.bss.backend.marche.favori.repository;

import bi.bss.backend.marche.favori.entity.FavoriProduit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriProduitRepository extends JpaRepository<FavoriProduit, Long> {
    List<FavoriProduit> findByUtilisateurId(Long utilisateurId);

    Optional<FavoriProduit> findByUtilisateurIdAndProduitId(Long utilisateurId, Long produitId);

    boolean existsByUtilisateurIdAndProduitId(Long utilisateurId, Long produitId);
}
