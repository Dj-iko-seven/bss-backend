package bi.bss.backend.institution.dto;

import java.util.UUID;

public record InstitutionLegereResponse(
        UUID id,
        String code,
        String name,
        String status,
        Long institutionPubliqueId
) {
}
