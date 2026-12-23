package bi.bss.backend.paiement.remboursement.repository;
import bi.bss.backend.paiement.remboursement.entity.HistoriqueRemboursement; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface HistoriqueRemboursementRepository extends JpaRepository<HistoriqueRemboursement,Long> { List<HistoriqueRemboursement> findByRemboursementIdOrderByDateCreationAsc(Long remboursementId); }
