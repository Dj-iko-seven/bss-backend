package bi.bss.backend.verificationentreprise.dto.response;

import bi.bss.backend.verificationentreprise.enums.StatutDemandeVerificationEntreprise;

import java.time.Instant;
import java.util.List;

public record DemandeVerificationResponse(
        Long id,
        Long profilEntrepriseId,
        StatutDemandeVerificationEntreprise statut,
        String motifRejet,
        Instant dateCreation,
        Instant dateModification,
        List<Long> documentIds
) {
}
