package bi.bss.backend.document.dto;

import bi.bss.backend.enums.ActionRegleAcces;
import bi.bss.backend.enums.CodeRole;
import bi.bss.backend.enums.StatutAntivirus;
import bi.bss.backend.enums.StatutDocument;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public final class DocumentDtos {

    private DocumentDtos() {
    }

    public record DocumentReponse(
            Long id,
            Long proprietaireUtilisateurId,
            Long typeDocumentId,
            String typeDocumentCode,
            String nomOriginal,
            String typeMime,
            Long taille,
            String empreinteSha256,
            StatutDocument statut,
            StatutAntivirus statutAntivirus,
            Instant dateDepot,
            Instant dateCreation
    ) {
    }

    public record TypeDocumentReponse(Long id, String code, String libelle, String description) {
    }

    public record TypeDocumentRequete(
            @NotBlank String code,
            @NotBlank String libelle,
            String description
    ) {
    }

    public record RegleAccesReponse(
            Long id,
            Long typeDocumentId,
            Long roleId,
            CodeRole roleCode,
            Long institutionId,
            ActionRegleAcces action,
            Boolean estAutorise
    ) {
    }

    public record RegleAccesRequete(
            @NotNull Long typeDocumentId,
            @NotNull Long roleId,
            Long institutionId,
            @NotNull ActionRegleAcces action,
            Boolean estAutorise
    ) {
    }
}
