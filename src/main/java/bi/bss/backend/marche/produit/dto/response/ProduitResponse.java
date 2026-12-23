package bi.bss.backend.marche.produit.dto.response;

import bi.bss.backend.marche.produit.entity.Produit;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProduitResponse(
        Long id,
        UUID referencePublique,
        Long vendeurUtilisateurId,
        Long categorieId,
        String nom,
        String description,
        BigDecimal prix,
        String devise,
        Integer quantiteDisponible,
        Boolean disponible,
        String localisationTextuelle,
        Produit.StatutProduit statut,
        Instant datePublication,
        Instant dateCreation
) {
}
