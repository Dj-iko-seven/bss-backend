package bi.bss.backend.paiement.transaction.repository;

import bi.bss.backend.paiement.transaction.entity.TransactionPaiement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionPaiementRepository extends JpaRepository<TransactionPaiement, Long> {
    List<TransactionPaiement> findByUtilisateurIdOrderByDateCreationDesc(Long utilisateurId);
}
