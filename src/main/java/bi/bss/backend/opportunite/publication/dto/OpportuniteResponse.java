package bi.bss.backend.opportunite.publication.dto;

import java.time.Instant;
import java.util.UUID;

public record OpportuniteResponse(
        Long id,
        UUID referencePublique,
        String typeOpportunite,
        String titre,
        String description,
        String organisationNom,
        String localisationTextuelle,
        Long categorieId,
        String statut,
        Instant datePublication,
        Instant dateLimite
) {
}
