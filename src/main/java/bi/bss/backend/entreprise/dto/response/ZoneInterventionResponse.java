package bi.bss.backend.entreprise.dto.response;

import java.time.Instant;

public record ZoneInterventionResponse(
        Long id,
        Long provinceId,
        Long communeId,
        String libelleZone,
        Instant dateCreation
) {
}
