package bi.bss.backend.paiement.transaction.repository;

import bi.bss.backend.paiement.transaction.entity.TransactionPaiement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransactionPaiementRepository extends JpaRepository<TransactionPaiement, Long> {
    List<TransactionPaiement> findByUtilisateurIdOrderByDateCreationDesc(Long utilisateurId);

    Optional<TransactionPaiement> findByReferenceInterne(String referenceInterne);

    List<TransactionPaiement> findByReferenceExterne(String referenceExterne);
}
