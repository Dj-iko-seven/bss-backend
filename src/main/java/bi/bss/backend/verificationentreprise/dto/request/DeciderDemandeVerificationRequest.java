package bi.bss.backend.verificationentreprise.dto.request;

import bi.bss.backend.verificationentreprise.enums.DecisionDemandeVerificationFinale;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DeciderDemandeVerificationRequest(
        @NotNull DecisionDemandeVerificationFinale decision,
        @Size(max = 4000) String motif
) {
}
