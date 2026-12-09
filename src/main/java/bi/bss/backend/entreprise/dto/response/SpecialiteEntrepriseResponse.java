package bi.bss.backend.entreprise.dto.response;

import java.time.Instant;

public record SpecialiteEntrepriseResponse(
        Long id,
        String libelle,
        Instant dateCreation
) {
}
