package bi.bss.backend.entreprise.repository;

import bi.bss.backend.entreprise.entity.ActiviteEntreprise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActiviteEntrepriseRepository extends JpaRepository<ActiviteEntreprise, Long> {
    List<ActiviteEntreprise> findByProfilEntrepriseId(Long profilEntrepriseId);
}
