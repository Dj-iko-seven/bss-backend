package bi.bss.backend.paiement.remboursement.repository;

import bi.bss.backend.paiement.remboursement.entity.Remboursement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RemboursementRepository extends JpaRepository<Remboursement, Long> {
}
