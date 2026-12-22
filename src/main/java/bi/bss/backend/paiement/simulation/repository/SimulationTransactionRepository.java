package bi.bss.backend.paiement.simulation.repository;

import bi.bss.backend.paiement.simulation.entity.SimulationTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SimulationTransactionRepository extends JpaRepository<SimulationTransaction, Long> {
    Optional<SimulationTransaction> findByReference(String reference);

    List<SimulationTransaction> findAllByOrderByCreatedAtDesc();

    List<SimulationTransaction> findByOrderIdOrderByCreatedAtDesc(Long orderId);
}
