package bi.bss.backend.institution.repository;

import bi.bss.backend.institution.entity.Institution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface InstitutionRepository extends JpaRepository<Institution, UUID>, JpaSpecificationExecutor<Institution> {

    boolean existsByCode(String code);

    List<Institution> findByStatusOrderByNameAsc(String status);
}
