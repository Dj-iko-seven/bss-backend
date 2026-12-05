package bi.bss.backend.audit.dto;

import bi.bss.backend.enums.CodeRole;
import bi.bss.backend.enums.NiveauGravite;
import bi.bss.backend.enums.ResultatOperation;

import java.time.Instant;

public final class AuditDtos {

    private AuditDtos() {
    }

    public record JournalReponse(
            Long id,
            Long utilisateurId,
            String utilisateurEmail,
            CodeRole roleCode,
            String action,
            String entite,
            Long entiteId,
            String adresseIp,
            String appareil,
            ResultatOperation resultat,
            Instant dateAction
    ) {
    }

    public record EvenementAuditReponse(
            Long id,
            Long utilisateurId,
            String typeEvenement,
            String entite,
            Long entiteId,
            Instant dateEvenement
    ) {
    }

    public record EvenementSecuriteReponse(
            Long id,
            Long utilisateurId,
            String typeEvenement,
            NiveauGravite niveauGravite,
            String adresseIp,
            String appareil,
            String detail,
            Instant dateEvenement
    ) {
    }
}
