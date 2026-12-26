package bi.bss.backend.entreprise.dto.response;

import java.time.Instant;

public record DocumentEntrepriseResponse(
        Long id,
        Long documentId,
        String typeJustificatif,
        String nomOriginal,
        String typeMime,
        Long taille,
        Instant dateCreation
) {
}
