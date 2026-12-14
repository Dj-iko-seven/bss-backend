package bi.bss.backend.audit.repository;

import bi.bss.backend.audit.entity.JournalActivite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JournalActiviteRepository extends JpaRepository<JournalActivite, Long> {

    @EntityGraph(attributePaths = {"utilisateur", "role"})
    Page<JournalActivite> findAllByOrderByDateActionDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"utilisateur", "role"})
    Page<JournalActivite> findByUtilisateurIdOrderByDateActionDesc(Long utilisateurId, Pageable pageable);
}
