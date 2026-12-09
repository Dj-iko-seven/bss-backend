package bi.bss.backend.verificationentreprise.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AttacherDocumentDemandeRequest(
        @NotNull Long documentId,
        @Size(max = 120) String typePiece
) {
}
