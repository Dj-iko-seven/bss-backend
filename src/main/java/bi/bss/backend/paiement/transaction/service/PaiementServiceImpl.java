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
        if (!"EN_ATTENTE".equals(s.getStatut())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La souscription n'est pas payable");
        }
        String canal = req.canal().toUpperCase(Locale.ROOT);
        if (!java.util.Set.of("LUMICASH", "ECOCASH", "BANQUE", "AUTRE").contains(canal)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Canal legacy invalide; utiliser le checkout Stripe TEST ou la simulation BSS");
        }
        TransactionPaiement t = new TransactionPaiement();
        t.setUtilisateur(s.getUtilisateur());
        t.setSouscription(s);
        t.setPrestataire(canal);
        t.setModePaiement(TransactionPaiement.ModePaiement.SIMULATION.name());
        t.setMontant(s.getFormule().getPrixMensuel());
        t.setDevise(s.getFormule().getDevise());
        t.setStatut(TransactionPaiement.StatutTransaction.PENDING.name());
        t.setReferenceInterne("TXN-" + java.util.UUID.randomUUID());
        return transactionRepo.save(t);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<TransactionPaiement> historique(Long utilisateurId) {
        return transactionRepo.findByUtilisateurIdOrderByDateCreationDesc(utilisateurId);
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionPaiement obtenir(Long utilisateurId, Long transactionId) {
        TransactionPaiement t = transactionRepo.findById(transactionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction introuvable"));
        if (!t.getUtilisateur().getId().equals(utilisateurId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction introuvable");
        return t;
    }

    @Override
    @Transactional(readOnly = true)
    public String recuTexte(Long utilisateurId, Long transactionId) {
        TransactionPaiement t = obtenir(utilisateurId, transactionId);
        String ref = t.getReferenceExterne() != null ? t.getReferenceExterne() : t.getReferenceInterne();
        String souscription = t.getSouscription() == null ? "-" : String.valueOf(t.getSouscription().getId());
        String formule = (t.getSouscription() != null && t.getSouscription().getFormule() != null)
                ? t.getSouscription().getFormule().getLibelle() : "-";
        StringBuilder sb = new StringBuilder();
        sb.append("RECU DE PAIEMENT BSS\n");
        sb.append("====================\n");
        sb.append("Transaction: ").append(t.getId()).append('\n');
        sb.append("Reference: ").append(ref == null ? "-" : ref).append('\n');
        sb.append("Statut: ").append(t.getStatut()).append('\n');
        sb.append("Mode: ").append(t.getModePaiement()).append('\n');
        sb.append("Prestataire: ").append(t.getPrestataire()).append('\n');
        sb.append("Montant: ").append(t.getMontant()).append(' ').append(t.getDevise()).append('\n');
        sb.append("Souscription: ").append(souscription).append('\n');
        sb.append("Formule: ").append(formule).append('\n');
        sb.append("Date: ").append(t.getDateCreation()).append('\n');
        sb.append("Mention: document informatif, non fiscal.\n");
        return sb.toString();
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<TransactionPaiement> listerAdmin() {
        return transactionRepo.findAll(org.springframework.data.domain.Sort.by(
                org.springframework.data.domain.Sort.Direction.DESC, "dateCreation"));
    }

    @Override
    @Transactional(readOnly = true)
    public String exporterCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append("id,reference,utilisateurId,souscriptionId,montant,devise,mode,prestataire,statut,dateCreation\n");
        for (TransactionPaiement t : listerAdmin()) {
            sb.append(csv(t.getId())).append(',')
                    .append(csv(t.getReferenceExterne() != null ? t.getReferenceExterne() : t.getReferenceInterne())).append(',')
                    .append(csv(t.getUtilisateur() == null ? null : t.getUtilisateur().getId())).append(',')
                    .append(csv(t.getSouscription() == null ? null : t.getSouscription().getId())).append(',')
                    .append(csv(t.getMontant())).append(',')
                    .append(csv(t.getDevise())).append(',')
                    .append(csv(t.getModePaiement())).append(',')
                    .append(csv(t.getPrestataire())).append(',')
                    .append(csv(t.getStatut())).append(',')
                    .append(csv(t.getDateCreation())).append('\n');
        }
        return sb.toString();
    }

    private String csv(Object v) {
        if (v == null) return "";
        String s = String.valueOf(v).replace("\"", "\"\"");
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) return "\"" + s + "\"";
        return s;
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
