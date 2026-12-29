package bi.bss.backend.securite.dto;

import bi.bss.backend.enums.CodeRole;
import bi.bss.backend.enums.StatutCompte;
import bi.bss.backend.enums.TypeInscription;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record InscriptionCitoyenRequete(
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, max = 100) String motDePasse,
            @NotBlank @Size(max = 100) String prenom,
            @NotBlank @Size(max = 100) String nom,
            @Size(max = 30) String telephone,
            LocalDate dateNaissance,
            Long provinceId,
            Long communeId,
            Long zoneId,
            Long collineId,
            @Pattern(regexp = "BI", message = "Seul le Burundi (BI) est autorise") String countryCode,
            String codeLangue
    ) {
    }

    public record DocumentInscriptionRequete(
            @NotNull Long documentId,
            @NotBlank String typeJustificatif
    ) {
    }

    public record InscriptionEntrepriseRequete(
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, max = 100) String motDePasse,
            @NotBlank @Size(max = 255) String nomOfficiel,
            @Size(max = 255) String nomCommercial,
            @Size(max = 100) String numeroEnregistrement,
            @Size(max = 100) String identifiantFiscal,
            @Size(max = 150) String secteurActivite,
            @Size(max = 30) String telephone,
            @Size(max = 255) String adresse,
            Long provinceId,
            Long communeId,
            @Pattern(regexp = "BI", message = "Seul le Burundi (BI) est autorise") String countryCode,
            Long documentLogoId,
            String informationsComplementaires,
            java.util.List<DocumentInscriptionRequete> documentsJustificatifs,
            String codeLangue
    ) {
    }

    public record InscriptionAgentPublicRequete(
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, max = 100) String motDePasse,
            @NotBlank @Size(max = 100) String prenom,
            @NotBlank @Size(max = 100) String nom,
            @Size(max = 30) String telephone,
            @NotNull Long institutionId,
            String ministereRattachement,
            String categorieInstitution,
            String adresseInstitution,
            Long provinceId,
            Long communeId,
            @Pattern(regexp = "BI", message = "Seul le Burundi (BI) est autorise") String countryCode,
            @NotBlank @Size(max = 150) String fonction,
            @Size(max = 150) String serviceDepartement,
            @Size(max = 30) String telephoneProfessionnel,
            @Size(max = 255) String emailProfessionnel,
            String responsabilites,
            java.util.List<DocumentInscriptionRequete> documentsJustificatifs,
            String codeLangue
    ) {
    }

    public record InscriptionUnifieeRequete(
            @NotNull TypeInscription typeCompte,
            @Valid InscriptionCitoyenRequete citoyen,
            @Valid InscriptionEntrepriseRequete entreprise,
            @Valid InscriptionAgentPublicRequete agentPublic
    ) {
    }

    public record OptionInscription(
            TypeInscription type,
            String libelle
    ) {
    }

    public record InscriptionReponse(
            UtilisateurReponse utilisateur,
            Long demandeId,
            String statutDemande
    ) {
    }

    public record ConnexionRequete(
            @NotBlank @Email String email,
            @NotBlank String motDePasse
    ) {
    }

    public record JetonReponse(
            String jeton,
            String type,
            long expiresDansSecondes,
            UtilisateurReponse utilisateur
    ) {
    }

    public record UtilisateurReponse(
            Long id,
            UUID referencePublique,
            String email,
            String telephone,
            StatutCompte statutCompte,
            Set<String> roles,
            boolean emailVerifie,
            boolean telephoneVerifie,
            String codeLangue,
            Instant dateCreation
    ) {
    }

    public record MiseAJourProfilRequete(
            @Size(max = 30) String telephone,
            String codeLangue
    ) {
    }

    public record ChangementMotDePasseRequete(
            @NotBlank String ancienMotDePasse,
            @NotBlank @Size(min = 8, max = 100) String nouveauMotDePasse
    ) {
    }

    public record MotDePasseOublieRequete(@NotBlank @Email String email) {
    }

    public record ReinitialisationMotDePasseRequete(
            @NotBlank String jeton,
            @NotBlank @Size(min = 8, max = 100) String nouveauMotDePasse
    ) {
    }

    public record VerifierCodeRequete(@NotBlank String code) {
    }

    public record SessionReponse(
            Long id,
            String adresseIp,
            String appareil,
            Instant dateCreation,
            Instant dateExpiration
    ) {
    }

    public record StatutCompteRequete(@NotNull StatutCompte statut) {
    }

    public record RoleReponse(
            Long id,
            CodeRole code,
            String libelle,
            String description,
            Set<String> permissions
    ) {
    }

    public record AssignationPermissionsRequete(@NotNull Set<String> permissions) {
    }

    public record PermissionReponse(
            Long id,
            String code,
            String libelle,
            String module
    ) {
    }
}
