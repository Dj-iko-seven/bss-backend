package bi.bss.backend.entreprise.dto.request;

import jakarta.validation.constraints.Size;

public record AjouterZoneInterventionRequest(
        Long provinceId,
        Long communeId,
        @Size(max = 255) String libelleZone
) {
}
