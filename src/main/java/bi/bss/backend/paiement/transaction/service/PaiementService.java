package bi.bss.backend.paiement.transaction.service;

import bi.bss.backend.paiement.transaction.dto.InitierPaiementRequest;
import bi.bss.backend.paiement.transaction.entity.TransactionPaiement;

public interface PaiementService {
    TransactionPaiement initier(Long utilisateurId, InitierPaiementRequest req);

    TransactionPaiement confirmerSucces(Long transactionId, String referenceProvider);
}
