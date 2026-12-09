package bi.bss.backend.entreprise.dto.response;

import java.time.Instant;

public record ActiviteEntrepriseResponse(
        Long id,
        String libelle,
        String description,
        Long secteurActiviteId,
        String secteurActiviteLibelle,
        Instant dateCreation
) {
}
