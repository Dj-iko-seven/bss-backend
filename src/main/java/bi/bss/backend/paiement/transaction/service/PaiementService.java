package bi.bss.backend.paiement.transaction.service;

import bi.bss.backend.paiement.transaction.dto.InitierPaiementRequest;
import bi.bss.backend.paiement.transaction.entity.TransactionPaiement;

import java.util.List;

public interface PaiementService {
    TransactionPaiement initier(Long utilisateurId, InitierPaiementRequest req);

    TransactionPaiement confirmerSucces(Long transactionId, String referenceProvider);

    List<TransactionPaiement> historique(Long utilisateurId);
    TransactionPaiement obtenir(Long utilisateurId, Long transactionId);

    String recuTexte(Long utilisateurId, Long transactionId);

    List<TransactionPaiement> listerAdmin();

    String exporterCsv();
}
