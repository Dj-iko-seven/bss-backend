package bi.bss.backend.cms.repository;

import bi.bss.backend.cms.entity.CarteCms;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CarteCmsRepository extends JpaRepository<CarteCms, Long> {

    List<CarteCms> findBySectionIdOrderByOrdreAffichageAsc(Long sectionId);
}
