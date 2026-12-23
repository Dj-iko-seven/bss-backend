package bi.bss.backend.paiement.remboursement.repository;

import bi.bss.backend.paiement.remboursement.entity.Remboursement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RemboursementRepository extends JpaRepository<Remboursement, Long> {
    java.util.List<Remboursement> findByTransactionUtilisateurIdOrderByDateCreationDesc(Long utilisateurId);
    java.util.List<Remboursement> findByTransactionId(Long transactionId);
    java.util.List<Remboursement> findAllByOrderByDateCreationDesc();
    java.util.Optional<Remboursement> findByReferencePrestataire(String referencePrestataire);
}
