package bi.bss.backend.service.repository;

import bi.bss.backend.enums.StatutCms;
import bi.bss.backend.service.entity.InformationOfficielle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InformationOfficielleRepository extends JpaRepository<InformationOfficielle, Long> {

    List<InformationOfficielle> findByInstitutionId(Long institutionId);

    List<InformationOfficielle> findByStatut(StatutCms statut);
}
