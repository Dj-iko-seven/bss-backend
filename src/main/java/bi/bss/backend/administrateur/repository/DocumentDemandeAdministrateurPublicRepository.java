package bi.bss.backend.administrateur.repository;

import bi.bss.backend.administrateur.entity.DocumentDemandeAdministrateurPublic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentDemandeAdministrateurPublicRepository
        extends JpaRepository<DocumentDemandeAdministrateurPublic, Long> {

    List<DocumentDemandeAdministrateurPublic> findByDemandeId(Long demandeId);

    boolean existsByDemandeIdAndDocumentId(Long demandeId, Long documentId);
}
