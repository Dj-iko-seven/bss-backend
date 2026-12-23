package bi.bss.backend.paiement.simulation.controller;

import bi.bss.backend.paiement.simulation.dto.PaymentInitiateRequest;
import bi.bss.backend.paiement.simulation.dto.PaymentInitiateResponse;
import bi.bss.backend.paiement.simulation.dto.PaymentStatusResponse;
import bi.bss.backend.paiement.simulation.entity.SimulationTransaction;
import bi.bss.backend.paiement.simulation.gateway.MobileMoneyGateway;
import bi.bss.backend.paiement.simulation.repository.SimulationTransactionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMINISTRATEUR')")
@Tag(name = "Paiements Mobile Money (Simulation)", description = "Simulation Lumicash/Ecocash (Burundi): initiation et consultation de statut.")
public class PaymentSimulationController {

    private final MobileMoneyGateway gateway;
    private final SimulationTransactionRepository repository;

    @Operation(summary = "Initier un paiement Mobile Money (simulation)", description = "Détecte l’opérateur via le préfixe (+257...), crée une transaction PENDING et déclenche un webhook asynchrone simulé.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Paiement initié (PENDING)",
                    content = @Content(schema = @Schema(implementation = PaymentInitiateResponse.class))),
            @ApiResponse(responseCode = "400", description = "Numéro invalide ou données incorrectes"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @PostMapping("/initiate")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentInitiateResponse initiate(@Valid @RequestBody PaymentInitiateRequest request) {
        MobileMoneyGateway.InitiationResult r = gateway.initierPaiement(
                request.phoneNumber(), request.amount(), request.orderId());
        return new PaymentInitiateResponse(r.reference(), r.provider(), r.ussdCode(), r.status());
    }

    @Operation(summary = "Consulter le statut d’une transaction", description = "Retourne le statut courant (PENDING/SUCCESS/FAILED) depuis la base.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statut retourné",
                    content = @Content(schema = @Schema(implementation = PaymentStatusResponse.class))),
            @ApiResponse(responseCode = "404", description = "Transaction introuvable"),
            @ApiResponse(responseCode = "500", description = "Erreur serveur")
    })
    @GetMapping("/{reference}/status")
    public PaymentStatusResponse status(@PathVariable String reference) {
        String st = gateway.verifierStatut(reference);
        return new PaymentStatusResponse(reference, st);
    }

    @Operation(summary = "Historique des paiements (simulation)", description = "Liste les transactions de simulation, les plus recentes d'abord. Filtrable par orderId.")
    @GetMapping("/history")
    public List<SimulationTransaction> history(@RequestParam(required = false) Long orderId) {
        if (orderId != null) {
            return repository.findByOrderIdOrderByCreatedAtDesc(orderId);
        }
        return repository.findAllByOrderByCreatedAtDesc();
    }

    @Operation(summary = "Mes paiements (alias historique)", description = "Alias de /api/payments/history, coherent avec /api/paiements/me.")
    @GetMapping("/me")
    public List<SimulationTransaction> myPayments(@RequestParam(required = false) Long orderId) {
        return history(orderId);
    }
}
