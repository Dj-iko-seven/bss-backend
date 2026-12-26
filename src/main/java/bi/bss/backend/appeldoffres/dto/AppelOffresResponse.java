package bi.bss.backend.appeldoffres.dto;

import java.time.Instant;
import java.util.UUID;

public record AppelOffresResponse(
        Long id,
        UUID referencePublique,
        String titre,
        String description,
        String organismeNom,
        String localisationTextuelle,
        Boolean estOfficielPublic,
        String statut,
        Instant datePublication,
        Instant dateLimite,
        Long institutionId,
        Boolean estArchive
) {
}
