package bi.bss.backend.paiement.transaction.repository;

import bi.bss.backend.paiement.transaction.entity.TransactionPaiement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.QueryHints;
import jakarta.persistence.QueryHint;

public interface TransactionPaiementRepository extends JpaRepository<TransactionPaiement, Long> {
    List<TransactionPaiement> findByUtilisateurIdOrderByDateCreationDesc(Long utilisateurId);

    Optional<TransactionPaiement> findByReferenceInterne(String referenceInterne);
    Optional<TransactionPaiement> findByStripeSessionId(String stripeSessionId);
    Optional<TransactionPaiement> findByStripePaymentIntentId(String paymentIntentId);

    List<TransactionPaiement> findByReferenceExterne(String referenceExterne);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000"))
    @org.springframework.data.jpa.repository.Query("select t from TransactionPaiement t where t.id = :id")
    Optional<TransactionPaiement> findByIdForUpdate(Long id);
}
