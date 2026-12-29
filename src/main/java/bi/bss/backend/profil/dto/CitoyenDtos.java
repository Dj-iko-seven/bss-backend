package bi.bss.backend.profil.dto;

import bi.bss.backend.enums.DecisionVerification;
import bi.bss.backend.enums.NiveauCompetence;
import bi.bss.backend.enums.ResultatVerification;
import bi.bss.backend.enums.StatutVerificationEntreprise;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.Instant;
import java.time.LocalDate;

public final class CitoyenDtos {

    private CitoyenDtos() {
    }

    public record ProfilCitoyenReponse(
            Long id,
            Long utilisateurId,
            String email,
            String prenom,
            String nom,
            String telephone,
            LocalDate dateNaissance,
            Long provinceId,
            Long communeId,
            Long zoneId,
            Long collineId,
            Long documentPhotoProfilId,
            Instant dateCreation,
            Instant dateModification,
            String countryCode
    ) {
    }

    public record ProfilCitoyenRequete(
            @NotBlank String prenom,
            @NotBlank String nom,
            String telephone,
            LocalDate dateNaissance,
            Long provinceId,
            Long communeId,
            Long zoneId,
            Long collineId,
            @Pattern(regexp = "BI", message = "Seul le Burundi (BI) est autorise") String countryCode,
            Long documentPhotoProfilId
    ) {
    }

    public record LocalisationCitoyenRequete(
            Long provinceId,
            Long communeId,
            Long zoneId,
            Long collineId,
            @Pattern(regexp = "BI", message = "Seul le Burundi (BI) est autorise") String countryCode
    ) {
    }

    public record CompetenceRequete(
            @NotBlank String libelle,
            NiveauCompetence niveau
    ) {
    }

    public record CompetenceReponse(Long id, String libelle, NiveauCompetence niveau) {
    }

    public record SpecialiteRequete(@NotNull Long specialiteId) {
    }

    public record SpecialiteReponse(Long id, Long specialiteId, String libelle) {
    }

    public record SpecialiteProfessionnelleRequete(@NotBlank String libelle, String description) {
    }

    public record SpecialiteProfessionnelleReponse(Long id, String libelle, String description) {
    }

    public record ProfilEntrepriseReponse(
            Long id,
            Long utilisateurId,
            String email,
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
            Instant dateCreation,
            Instant dateModification
    ) {
    }

    public record ProfilEntrepriseRequete(
            @NotBlank String nomOfficiel,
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
            Long documentLogoId
    ) {
    }

    public record VerificationEntrepriseRequete(
            @NotNull ResultatVerification resultat,
            String observations
    ) {
    }

    public record DecisionEntrepriseRequete(
            @NotNull DecisionVerification decision,
            String motif
    ) {
    }
}

