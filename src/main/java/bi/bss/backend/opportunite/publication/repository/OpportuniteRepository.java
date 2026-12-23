package bi.bss.backend.opportunite.publication.repository;

import bi.bss.backend.opportunite.publication.entity.Opportunite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OpportuniteRepository extends JpaRepository<Opportunite, Long> {
    Optional<Opportunite> findByReferencePublique(UUID referencePublique);

    Page<Opportunite> findByStatutAndEstSupprimeLogiqueFalse(String statut, Pageable pageable);

    Page<Opportunite> findByPublieParIdAndEstSupprimeLogiqueFalse(Long utilisateurId, Pageable pageable);
}
