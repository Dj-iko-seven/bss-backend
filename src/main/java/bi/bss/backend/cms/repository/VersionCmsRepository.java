package bi.bss.backend.cms.repository;

import bi.bss.backend.cms.entity.VersionCms;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VersionCmsRepository extends JpaRepository<VersionCms, Long> {

    List<VersionCms> findByPageIdOrderByNumeroDesc(Long pageId);

    Optional<VersionCms> findFirstByPageIdOrderByNumeroDesc(Long pageId);
}
