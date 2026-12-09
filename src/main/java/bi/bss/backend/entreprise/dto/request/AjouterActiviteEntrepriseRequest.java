package bi.bss.backend.entreprise.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AjouterActiviteEntrepriseRequest(
        @NotBlank @Size(max = 255) String libelle,
        String description,
        Long secteurActiviteId
) {
}
