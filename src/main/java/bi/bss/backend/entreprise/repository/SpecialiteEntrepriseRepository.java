package bi.bss.backend.entreprise.repository;

import bi.bss.backend.entreprise.entity.SpecialiteEntreprise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpecialiteEntrepriseRepository extends JpaRepository<SpecialiteEntreprise, Long> {
    List<SpecialiteEntreprise> findByProfilEntrepriseId(Long profilEntrepriseId);

    boolean existsByProfilEntrepriseIdAndLibelleIgnoreCase(Long profilEntrepriseId, String libelle);
}
