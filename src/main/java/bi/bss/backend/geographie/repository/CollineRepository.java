package bi.bss.backend.geographie.repository;

import bi.bss.backend.geographie.entity.Colline;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CollineRepository extends JpaRepository<Colline, Long> {

    List<Colline> findByZoneId(Long zoneId);
}
