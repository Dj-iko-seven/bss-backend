package bi.bss.backend.verificationentreprise.dto.response;

import bi.bss.backend.verificationentreprise.enums.DecisionDemandeVerificationFinale;

import java.time.Instant;

public record HistoriqueDecisionResponse(
        Long id,
        Long demandeId,
        Long decideurUtilisateurId,
        DecisionDemandeVerificationFinale decision,
        String motif,
        Instant dateDecision
) {
}
