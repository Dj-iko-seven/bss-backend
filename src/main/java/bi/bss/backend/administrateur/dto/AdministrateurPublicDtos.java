package bi.bss.backend.administrateur.dto;

import bi.bss.backend.enums.DecisionDemandeAdminPublic;
import bi.bss.backend.enums.ResultatVerification;
import bi.bss.backend.enums.StatutDemandeAdminPublic;
import bi.bss.backend.enums.StatutProfessionnel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public final class AdministrateurPublicDtos {

    private AdministrateurPublicDtos() {
    }

    public record DemandeReponse(
            Long id,
            Long utilisateurId,
            String utilisateurEmail,
            Long institutionId,
            String institutionNom,
            String fonction,
            String serviceDepartement,
            String telephoneProfessionnel,
            String emailProfessionnel,
            String responsabilites,
            StatutDemandeAdminPublic statut,
            String motifRejet,
            Instant dateCreation,
            Instant dateModification
    ) {
    }

    public record DemandeRequete(
            @NotNull Long institutionId,
            @NotBlank String fonction,
            String serviceDepartement,
            String telephoneProfessionnel,
            String emailProfessionnel,
            String responsabilites
    ) {
    }

    public record VerificationRequete(
            @NotNull ResultatVerification resultat,
            String observations
    ) {
    }

    public record DecisionRequete(
            @NotNull DecisionDemandeAdminPublic decision,
            String motif
    ) {
    }

    public record DocumentDemandeRequete(
            @NotNull Long documentId,
            @NotBlank String typeJustificatif
    ) {
    }

    public record DocumentDemandeReponse(
            Long id,
            Long demandeId,
            Long documentId,
            String typeJustificatif
    ) {
    }

    public record ProfilReponse(
            Long id,
            Long utilisateurId,
            String email,
            Long institutionId,
            String institutionNom,
            String fonction,
            String serviceDepartement,
            String telephoneProfessionnel,
            String emailProfessionnel,
            StatutProfessionnel statutProfessionnel,
            Instant dateRattachement,
            Instant dateCreation,
            Instant dateModification
    ) {
    }

    public record ProfilRequete(
            @NotBlank String fonction,
            String serviceDepartement,
            String telephoneProfessionnel,
            String emailProfessionnel
    ) {
    }
}
