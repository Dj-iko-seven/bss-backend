package bi.bss.backend.service.repository;

import bi.bss.backend.service.entity.EtapeProcedure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EtapeProcedureRepository extends JpaRepository<EtapeProcedure, Long> {

    List<EtapeProcedure> findByProcedureIdOrderByOrdreAffichageAsc(Long procedureId);
}
