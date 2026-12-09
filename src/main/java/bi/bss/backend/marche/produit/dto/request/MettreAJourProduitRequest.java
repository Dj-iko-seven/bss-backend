package bi.bss.backend.marche.produit.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record MettreAJourProduitRequest(
        @NotBlank @Size(max = 255) String nom,
        String description,
        @NotNull @DecimalMin("0") BigDecimal prix,
        @Size(max = 10) String devise,
        Integer quantiteDisponible,
        @Size(max = 255) String localisationTextuelle,
        Long categorieId
) {
}
