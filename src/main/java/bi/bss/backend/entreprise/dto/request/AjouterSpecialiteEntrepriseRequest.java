package bi.bss.backend.entreprise.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AjouterSpecialiteEntrepriseRequest(
        @NotBlank @Size(max = 200) String libelle
) {
}
