package bi.bss.backend.marche.categorie.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreerCategorieProduitRequest(
        @NotBlank @Size(max = 80) String code,
        @NotBlank @Size(max = 150) String libelle,
        String description,
        Long parentId
) {
}
