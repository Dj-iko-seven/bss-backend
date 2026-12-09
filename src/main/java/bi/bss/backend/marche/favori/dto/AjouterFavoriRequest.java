package bi.bss.backend.marche.favori.dto;

import jakarta.validation.constraints.NotNull;

public record AjouterFavoriRequest(
        @NotNull Long produitId
) {
}
