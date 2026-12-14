package bi.bss.backend.audit.repository;

import bi.bss.backend.audit.entity.EvenementAudit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvenementAuditRepository extends JpaRepository<EvenementAudit, Long> {

    @EntityGraph(attributePaths = {"utilisateur"})
    Page<EvenementAudit> findAllByOrderByDateEvenementDesc(Pageable pageable);
}
