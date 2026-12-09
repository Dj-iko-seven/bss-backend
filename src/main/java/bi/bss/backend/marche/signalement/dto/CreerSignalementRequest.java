package bi.bss.backend.marche.signalement.dto;

import jakarta.validation.constraints.NotBlank;

public record CreerSignalementRequest(
        @NotBlank String motif,
        String description
) {
}
