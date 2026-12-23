package bi.bss.backend.appeldoffres.repository;

import bi.bss.backend.appeldoffres.entity.SoumissionAppelOffres;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SoumissionAppelOffresRepository extends JpaRepository<SoumissionAppelOffres, Long> {
    boolean existsByAppelOffresIdAndSoumissionnaireId(Long appelId, Long utilisateurId);
    List<SoumissionAppelOffres> findBySoumissionnaireIdOrderByDateCreationDesc(Long utilisateurId);
    List<SoumissionAppelOffres> findByAppelOffresIdOrderByDateCreationDesc(Long appelId);
}
