package bi.bss.backend.appeldoffres.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreerAppelOffresRequest(
        @NotBlank @Size(max = 255) String titre,
        @NotBlank String description,
        @Size(max = 255) String organismeNom,
        @Size(max = 255) String localisationTextuelle,
        Instant dateLimite,
        Long institutionId,
        Boolean estOfficielPublic
) {
}

