package bi.bss.backend.marche.moderation.dto;

import jakarta.validation.constraints.NotBlank;

public record DeciderModerationRequest(
        @NotBlank String action, // MASQUER, RETIRER, AUTRE
        String commentaire
) {
}
