package bi.bss.backend.audit.repository;

import bi.bss.backend.audit.entity.EvenementSecurite;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvenementSecuriteRepository extends JpaRepository<EvenementSecurite, Long> {
}
