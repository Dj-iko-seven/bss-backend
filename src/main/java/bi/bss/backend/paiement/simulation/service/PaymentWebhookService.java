package bi.bss.backend.paiement.simulation.service;

import bi.bss.backend.paiement.simulation.dto.WebhookPayload;
import bi.bss.backend.paiement.simulation.entity.SimulationTransaction;
import bi.bss.backend.paiement.simulation.repository.SimulationTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentWebhookService {

    private final SimulationTransactionRepository repository;

    @Transactional
    public void handleWebhook(WebhookPayload payload) {
        String status = payload.status() == null ? "" : payload.status().toUpperCase();
        if (!"SUCCESS".equals(status) && !"FAILED".equals(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status doit etre SUCCESS ou FAILED");
        }
        SimulationTransaction tx = repository.findByReference(payload.reference())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction introuvable"));

        log.info("WEBHOOK_RECEIVED ref={} status={}", payload.reference(), status);

        if (SimulationTransaction.Status.SUCCESS.name().equals(tx.getStatus())
                || SimulationTransaction.Status.FAILED.name().equals(tx.getStatus())) {
            log.info("WEBHOOK idempotent: transaction deja {} ref={}", tx.getStatus(), tx.getReference());
            return;
        }

        tx.setStatus(status);
        repository.save(tx);
        log.info("STATUS_UPDATED ref={} -> {} (orderId={})", tx.getReference(), status, tx.getOrderId());

        // Ici: mettre a jour la commande associee (PAID / PAYMENT_FAILED) si Order existe.
        // Comme pas de module Order visible, on loggue l'intention.
        if ("SUCCESS".equals(status)) {
            log.info("ORDER_UPDATE orderId={} -> PAID", tx.getOrderId());
        } else {
            log.info("ORDER_UPDATE orderId={} -> PAYMENT_FAILED", tx.getOrderId());
        }
    }
}
