package bi.bss.backend.appeldoffres.repository;
import bi.bss.backend.appeldoffres.entity.DocumentAppelOffres;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface DocumentAppelOffresRepository extends JpaRepository<DocumentAppelOffres, Long> {
 List<DocumentAppelOffres> findByAppelOffresId(Long appelOffresId);
 boolean existsByAppelOffresIdAndDocumentId(Long appelOffresId, Long documentId);
}
