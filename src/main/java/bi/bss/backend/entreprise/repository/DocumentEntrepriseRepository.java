package bi.bss.backend.entreprise.repository;

import bi.bss.backend.entreprise.entity.DocumentEntreprise;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentEntrepriseRepository extends JpaRepository<DocumentEntreprise, Long> {
    List<DocumentEntreprise> findByProfilEntrepriseId(Long profilEntrepriseId);
    boolean existsByProfilEntrepriseIdAndDocumentId(Long profilEntrepriseId, Long documentId);
}
