package bi.bss.backend.entreprise.repository;

import bi.bss.backend.entreprise.entity.ZoneInterventionEntreprise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ZoneInterventionEntrepriseRepository extends JpaRepository<ZoneInterventionEntreprise, Long> {
    List<ZoneInterventionEntreprise> findByProfilEntrepriseId(Long profilEntrepriseId);
}
