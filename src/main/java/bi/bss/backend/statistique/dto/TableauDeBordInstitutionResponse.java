package bi.bss.backend.statistique.dto;

public record TableauDeBordInstitutionResponse(
        Long institutionId,
        long totalServicesPublies,
        long totalDemandesAssistance,
        long demandesAssistanceEnCours,
        long demandesAssistanceResolues
) {}
