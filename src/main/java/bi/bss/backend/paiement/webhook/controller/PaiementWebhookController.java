package bi.bss.backend.paiement.webhook.controller;

import bi.bss.backend.paiement.transaction.entity.TransactionPaiement;
import bi.bss.backend.paiement.transaction.repository.TransactionPaiementRepository;
import bi.bss.backend.paiement.transaction.service.PaiementService;
import bi.bss.backend.paiement.webhook.dto.WebhookPaiementRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

@RestController
@RequestMapping("/api/paiements/webhook")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Webhooks Paiement", description = "Callbacks de paiement sécurisés par secret et signature HMAC.")
public class PaiementWebhookController {

    private final TransactionPaiementRepository transactionRepo;
    private final PaiementService paiementService;

    @Operation(summary = "Webhook de confirmation de paiement", description = "Met à jour la transaction selon le statut reçu (SUCCES ou ECHEC).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Webhook traité"),
            @ApiResponse(responseCode = "401", description = "Secret ou signature invalide"),
            @ApiResponse(responseCode = "404", description = "Transaction introuvable")
    })
    @PostMapping
    @Transactional
    public TransactionPaiement webhook(
            @RequestHeader(value = "X-Webhook-Secret", required = false) String secret,
            @RequestHeader(value = "X-Signature", required = false) String signature,
            @RequestBody WebhookPaiementRequest req
    ) {
        String expectedSecret = System.getenv("PAYMENT_WEBHOOK_SECRET");
        if (expectedSecret != null && !expectedSecret.isBlank() && (secret == null || !expectedSecret.equals(secret))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Webhook secret invalide");
        }

        String hmacSecret = System.getenv("PAYMENT_WEBHOOK_HMAC_SECRET");
        if (hmacSecret != null && !hmacSecret.isBlank()) {
            String payload = (req.referenceInterne() != null ? req.referenceInterne() : "") + "|"
                    + (req.referenceExterne() != null ? req.referenceExterne() : "") + "|"
                    + (req.statut() != null ? req.statut() : "");
            String expectedSig = hmacSha256Hex(hmacSecret, payload);
            if (signature == null || !MessageDigest.isEqual(expectedSig.getBytes(StandardCharsets.UTF_8), signature.getBytes(StandardCharsets.UTF_8))) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Signature webhook invalide");
            }
        }

        TransactionPaiement t = null;
        if (req.referenceInterne() != null && !req.referenceInterne().isBlank()) {
            t = transactionRepo.findByReferenceInterne(req.referenceInterne()).orElse(null);
        }
        if (t == null && req.referenceExterne() != null && !req.referenceExterne().isBlank()) {
            t = transactionRepo.findByReferenceExterne(req.referenceExterne()).stream().findFirst().orElse(null);
        }
        if (t == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction introuvable (reference requise)");
        }

        String st = req.statut() != null ? req.statut().toUpperCase(Locale.ROOT) : "";
        log.info("Paiement webhook recu refInterne={} refExterne={} statut={}", t.getReferenceInterne(), t.getReferenceExterne(), st);

        if ("SUCCES".equals(st) || "SUCCESS".equals(st)) {
            if (req.message() != null) t.setPayloadWebhook(req.message());
            return paiementService.confirmerSucces(t.getId(), req.referenceExterne());
        } else if ("ECHEC".equals(st) || "ECHOUE".equals(st) || "FAILED".equals(st)) {
            if (TransactionPaiement.StatutTransaction.SUCCESS.name().equalsIgnoreCase(t.getStatut())) {
                log.warn("Webhook ECHEC ignore: transaction deja SUCCESS id={}", t.getId());
                return t;
            }
            if (TransactionPaiement.StatutTransaction.FAILED.name().equalsIgnoreCase(t.getStatut())) {
                return t;
            }
            t.setStatut(TransactionPaiement.StatutTransaction.FAILED.name());
            t.setPayloadWebhook(req.message());
            return transactionRepo.save(t);
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Statut webhook invalide");
    }

    private static String hmacSha256Hex(String secret, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] out = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(out.length * 2);
            for (byte b : out) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("HMAC error", e);
        }
    }
}
