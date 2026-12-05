package bi.bss.backend.audit.repository;

import bi.bss.backend.audit.entity.EvenementAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvenementAuditRepository extends JpaRepository<EvenementAudit, Long> {
}
