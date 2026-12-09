package bi.bss.backend.opportunite.publication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreerOpportuniteRequest(
        @NotBlank @Size(max = 60) String typeOpportunite,
        @NotBlank @Size(max = 255) String titre,
        @NotBlank String description,
        @Size(max = 255) String organisationNom,
        @Size(max = 255) String localisationTextuelle,
        Long categorieId,
        Instant dateLimite
) {
}
