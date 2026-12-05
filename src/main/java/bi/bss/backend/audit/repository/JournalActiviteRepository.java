package bi.bss.backend.audit.repository;

import bi.bss.backend.audit.entity.JournalActivite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JournalActiviteRepository extends JpaRepository<JournalActivite, Long> {

    List<JournalActivite> findByUtilisateurIdOrderByDateActionDesc(Long utilisateurId);
}
