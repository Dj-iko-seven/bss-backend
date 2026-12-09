package bi.bss.backend.marche.image.dto;

import jakarta.validation.constraints.NotNull;

public record AjouterImageProduitRequest(
        @NotNull Long documentId,
        Integer ordre,
        Boolean principale
) {
}
