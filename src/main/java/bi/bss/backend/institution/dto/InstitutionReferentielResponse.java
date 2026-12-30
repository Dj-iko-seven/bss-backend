package bi.bss.backend.institution.dto;

import java.util.UUID;

public record InstitutionReferentielResponse(
        String code,
        String name,
        String type,
        boolean disponible,
        UUID id
) {
}
