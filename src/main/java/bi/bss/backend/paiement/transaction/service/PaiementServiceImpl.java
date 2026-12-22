package bi.bss.backend.paiement.transaction.service;

import bi.bss.backend.abonnement.souscription.entity.Souscription;
import bi.bss.backend.abonnement.souscription.repository.SouscriptionRepository;
import bi.bss.backend.paiement.transaction.dto.InitierPaiementRequest;
import bi.bss.backend.paiement.transaction.entity.TransactionPaiement;
import bi.bss.backend.paiement.transaction.repository.TransactionPaiementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class PaiementServiceImpl implements PaiementService {

    private final TransactionPaiementRepository transactionRepo;
    private final SouscriptionRepository souscriptionRepo;

    @Override
    public TransactionPaiement initier(Long utilisateurId, InitierPaiementRequest req) {
        Souscription s = souscriptionRepo.findById(req.souscriptionId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Souscription introuvable"));
        if (!s.getUtilisateur().getId().equals(utilisateurId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces refuse");
        }
        TransactionPaiement t = new TransactionPaiement();
        t.setUtilisateur(s.getUtilisateur());
        t.setSouscription(s);
        try {
            t.setPrestataire(req.canal() != null ? req.canal().toUpperCase(Locale.ROOT) : "AUTRE");
        } catch (Exception ignored) {
            t.setPrestataire("AUTRE");
        }
        t.setMontant(req.montant());
        t.setDevise(req.devise() != null && !req.devise().isBlank() ? req.devise() : "FBu");
        t.setStatut(TransactionPaiement.StatutTransaction.PENDING.name());
        t.setReferenceExterne(req.referenceExterne());
        t.setReferenceInterne("TXN-" + System.currentTimeMillis() + "-" + (int) (Math.random() * 1000));
        return transactionRepo.save(t);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<TransactionPaiement> historique(Long utilisateurId) {
        return transactionRepo.findByUtilisateurIdOrderByDateCreationDesc(utilisateurId);
    }

    @Override
    public TransactionPaiement confirmerSucces(Long transactionId, String referenceProvider) {
        TransactionPaiement t = transactionRepo.findById(transactionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction introuvable"));
        if (TransactionPaiement.StatutTransaction.SUCCESS.name().equalsIgnoreCase(t.getStatut())) {
            return t; // idempotent
        }
        if (TransactionPaiement.StatutTransaction.FAILED.name().equalsIgnoreCase(t.getStatut())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Transaction deja en echec");
        }
        t.setStatut(TransactionPaiement.StatutTransaction.SUCCESS.name());
        if (referenceProvider != null && !referenceProvider.isBlank()) {
            t.setReferenceExterne(referenceProvider);
        }
        Souscription s = t.getSouscription();
        if (s != null) {
            s.setStatut(bi.bss.backend.abonnement.souscription.entity.Souscription.StatutSouscription.ACTIVE.name());
            Instant now = Instant.now();
            Integer duree = s.getFormule() != null ? s.getFormule().getDureeJours() : null;
            s.setDateDebut(now);
            s.setDateFin(duree != null ? now.plus(duree, ChronoUnit.DAYS) : now.plus(30, ChronoUnit.DAYS));
            souscriptionRepo.save(s);
        }
        return transactionRepo.save(t);
    }
}
