package bi.bss.backend.entreprise.dto.response;

import bi.bss.backend.enums.StatutVerificationEntreprise;

import java.time.Instant;

public record EntrepriseResponse(
        Long id,
        Long utilisateurId,
        String nomOfficiel,
        String nomCommercial,
        String numeroEnregistrement,
        String identifiantFiscal,
        String secteurActivite,
        String descriptionActivite,
        String telephoneEntreprise,
        String emailEntreprise,
        String adresse,
        Long localisationId,
        Long provinceId,
        Long communeId,
        String informationsComplementaires,
        StatutVerificationEntreprise statutVerification,
        Long documentLogoId,
        boolean estSupprime,
        Instant dateCreation,
        Instant dateModification
) {
}
