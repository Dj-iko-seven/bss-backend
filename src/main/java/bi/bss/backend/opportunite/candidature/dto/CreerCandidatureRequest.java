package bi.bss.backend.opportunite.candidature.dto;

import jakarta.validation.constraints.NotNull;

public record CreerCandidatureRequest(
        @NotNull Long opportuniteId,
        String message
) {
}
