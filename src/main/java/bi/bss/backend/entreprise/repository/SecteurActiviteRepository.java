package bi.bss.backend.entreprise.repository;

import bi.bss.backend.entreprise.entity.SecteurActivite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SecteurActiviteRepository extends JpaRepository<SecteurActivite, Long> {
    Optional<SecteurActivite> findByCode(String code);
}
