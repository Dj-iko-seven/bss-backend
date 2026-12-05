package bi.bss.backend.service.repository;

import bi.bss.backend.service.entity.ExigenceProcedure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExigenceProcedureRepository extends JpaRepository<ExigenceProcedure, Long> {

    List<ExigenceProcedure> findByProcedureId(Long procedureId);
}
