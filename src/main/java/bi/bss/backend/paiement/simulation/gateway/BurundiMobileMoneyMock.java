package bi.bss.backend.paiement.simulation.gateway;

import bi.bss.backend.paiement.simulation.entity.SimulationTransaction;
import bi.bss.backend.paiement.simulation.repository.SimulationTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
@Slf4j
public class BurundiMobileMoneyMock implements MobileMoneyGateway {

    private static final AtomicLong SEQ = new AtomicLong(0);

    private final SimulationTransactionRepository repository;

    @Value("${bss.payment.simulation.delay-ms:3000}")
    private long delayMs;

    @Value("${bss.payment.simulation.webhook-url:http://localhost:8080/api/webhooks/payment}")
    private String webhookUrl;

    @Value("${server.port:8080}")
    private String serverPort;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    @Transactional
    public InitiationResult initierPaiement(String phoneNumber, BigDecimal amount, Long orderId) {
        String normalized = normalizePhone(phoneNumber);
        String provider = detectProvider(normalized);
        String ussd = "LUMICASH".equals(provider) ? "*163#" : "*150#";
        String ref = generateReference();

        SimulationTransaction tx = new SimulationTransaction();
        tx.setOrderId(orderId);
        tx.setReference(ref);
        tx.setProvider(provider);
        tx.setPhoneNumber(normalized);
        tx.setAmount(amount);
        tx.setStatus(SimulationTransaction.Status.PENDING.name());
        repository.save(tx);

        log.info("INITIATED ref={} provider={} orderId={} phone={} amount={}", ref, provider, orderId, normalized, amount);

        dispatchWebhookAsync(ref, normalized);

        return new InitiationResult(ref, provider, ussd, SimulationTransaction.Status.PENDING.name());
    }

    @Override
    @Transactional(readOnly = true)
    public String verifierStatut(String reference) {
        return repository.findByReference(reference)
                .map(SimulationTransaction::getStatus)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction introuvable"));
    }

    @Async
    public void dispatchWebhookAsync(String reference, String phoneNumber) {
        log.info("WEBHOOK_DISPATCHED ref={} (scheduled in {}ms)", reference, delayMs);
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Webhook dispatch interrupted for ref={}", reference);
            return;
        }
        String status = phoneNumber != null && phoneNumber.endsWith("0000")
                ? SimulationTransaction.Status.FAILED.name()
                : SimulationTransaction.Status.SUCCESS.name();
        try {
            String url = webhookUrl;
            // if default contains localhost port, try to use serverPort
            if (url.contains("localhost:8080") && serverPort != null && !serverPort.isBlank()) {
                url = url.replace("8080", serverPort);
            }
            restTemplate.postForEntity(url, new WebhookCall(reference, status), String.class);
        } catch (Exception e) {
            log.error("Failed to call webhook for ref={} status={} err={}", reference, status, e.getMessage());
        }
    }

    private String normalizePhone(String phoneNumber) {
        if (phoneNumber == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Numero de telephone requis");
        }
        String p = phoneNumber.trim().replace(" ", "");
        if (p.startsWith("+257")) {
            p = p.substring(1); // 257...
        }
        if (!p.matches("^257(61|62|68|69|71|72|76|79)\\d{6}$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Numero invalide. Formats acceptes: +257XXXXXXXX ou 257XXXXXXXX (prefixes BI valides)");
        }
        return p;
    }

    private String detectProvider(String normalized257) {
        String prefix = normalized257.substring(3, 5); // after 257
        if (prefix.matches("61|62|68|69")) {
            return "LUMICASH";
        }
        if (prefix.matches("71|72|76|79")) {
            return "ECOCASH";
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Operateur non supporte pour ce prefixe");
    }

    private String generateReference() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        long n = SEQ.incrementAndGet() % 100000;
        return String.format(Locale.ROOT, "TXN-%s-%05d", date, n);
    }

    public record WebhookCall(String reference, String status) {
    }
}
