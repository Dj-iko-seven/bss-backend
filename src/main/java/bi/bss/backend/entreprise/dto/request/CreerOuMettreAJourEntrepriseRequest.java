package bi.bss.backend.entreprise.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreerOuMettreAJourEntrepriseRequest(
        @NotBlank @Size(max = 255) String nomOfficiel,
        @Size(max = 255) String nomCommercial,
        @Size(max = 100) String numeroEnregistrement,
        @Size(max = 100) String identifiantFiscal,
        @Size(max = 255) String secteurActivite,
        String descriptionActivite,
        @Size(max = 30) String telephoneEntreprise,
        @Email @Size(max = 255) String emailEntreprise,
        @Size(max = 255) String adresse,
        Long localisationId,
        Long provinceId,
        Long communeId,
        String informationsComplementaires
) {
}
