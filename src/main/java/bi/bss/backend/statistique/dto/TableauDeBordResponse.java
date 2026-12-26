package bi.bss.backend.statistique.dto;

public record TableauDeBordResponse(
        long totalProduitsPublies,
        long totalOpportunitesPubliees,
        long totalAppelsOffresPublies,
        long totalServicesPublies,
        long totalDemandesAssistance,
        Long institutionId
) {}
