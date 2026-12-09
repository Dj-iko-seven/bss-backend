package bi.bss.backend.appeldoffres.repository;

import bi.bss.backend.appeldoffres.entity.AppelOffres;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AppelOffresRepository extends JpaRepository<AppelOffres, Long> {
    Optional<AppelOffres> findByReferencePublique(UUID referencePublique);

    Page<AppelOffres> findByStatutAndEstSupprimeLogiqueFalse(String statut, Pageable pageable);
}
