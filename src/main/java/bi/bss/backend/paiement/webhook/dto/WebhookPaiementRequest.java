package bi.bss.backend.paiement.webhook.dto;

public record WebhookPaiementRequest(
        String referenceInterne,
        String referenceExterne,
        String statut, // SUCCES, ECHEC
        String message
) {
}
