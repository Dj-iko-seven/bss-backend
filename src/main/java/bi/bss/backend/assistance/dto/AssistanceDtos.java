package bi.bss.backend.assistance.dto;

import bi.bss.backend.enums.StatutAssistance;
import bi.bss.backend.enums.TypeDemandeAssistance;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public final class AssistanceDtos {

    private AssistanceDtos() {
    }

    public record DemandeReponse(
            Long id,
            String reference,
            Long utilisateurId,
            String utilisateurEmail,
            Long institutionId,
            String institutionNom,
            TypeDemandeAssistance typeDemande,
            String titre,
            String description,
            StatutAssistance statut,
            Instant dateCloture,
            Instant dateCreation,
            Instant dateModification
    ) {
    }

    public record DemandeRequete(
            @NotNull TypeDemandeAssistance typeDemande,
            @NotBlank String titre,
            @NotBlank String description,
            Long institutionId
    ) {
    }

    public record MessageReponse(
            Long id,
            Long demandeId,
            Long auteurUtilisateurId,
            String auteurEmail,
            String contenu,
            Boolean estInterne,
            Instant dateCreation
    ) {
    }

    public record MessageRequete(
            @NotBlank String contenu,
            Boolean estInterne
    ) {
    }

    public record PieceJointeReponse(
            Long id,
            Long demandeId,
            Long messageId,
            Long documentId,
            Instant dateCreation
    ) {
    }

    public record PieceJointeRequete(
            @NotNull Long documentId,
            Long messageId
    ) {
    }

    public record ChangementStatutRequete(@NotNull StatutAssistance statut) {
    }

    public record HistoriqueReponse(
            Long id,
            String statutPrecedent,
            StatutAssistance statutNouveau,
            Long utilisateurId,
            Instant dateChangement
    ) {
    }

    public record DetailDemandeReponse(
            DemandeReponse demande,
            List<MessageReponse> messages,
            List<PieceJointeReponse> piecesJointes,
            List<HistoriqueReponse> historique
    ) {
    }
}
