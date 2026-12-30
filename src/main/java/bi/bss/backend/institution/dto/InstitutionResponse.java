package bi.bss.backend.institution.dto;

import java.time.Instant;
import java.util.UUID;

public record InstitutionResponse(
        UUID id,
        String code,
        String name,
        String type,
        String status,
        String contactEmail,
        String contactPhone,
        String address,
        Long institutionPubliqueId,
        Instant createdAt,
        Instant updatedAt
) {
}
