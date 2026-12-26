package bi.bss.backend.marche.produit.repository;

import bi.bss.backend.marche.produit.entity.Produit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProduitRepository extends JpaRepository<Produit, Long> {
    Optional<Produit> findByReferencePublique(UUID referencePublique);

    Page<Produit> findByVendeurUtilisateurId(Long vendeurUtilisateurId, Pageable pageable);

    long countByVendeurUtilisateurIdAndStatutInAndEstSupprimeLogiqueFalse(
            Long vendeurUtilisateurId, java.util.Collection<Produit.StatutProduit> statuts);

    long countByVendeurUtilisateurIdAndEstSupprimeLogiqueFalse(Long vendeurUtilisateurId);

    long countByVendeurUtilisateurIdAndStatutAndEstSupprimeLogiqueFalse(
            Long vendeurUtilisateurId, Produit.StatutProduit statut);

    Page<Produit> findByStatut(Produit.StatutProduit statut, Pageable pageable);

    Page<Produit> findByStatutAndDisponibleTrue(Produit.StatutProduit statut, Pageable pageable);
}
