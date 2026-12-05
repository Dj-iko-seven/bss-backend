package bi.bss.backend.service.repository;

import bi.bss.backend.service.entity.HistoriqueServicePublic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoriqueServicePublicRepository extends JpaRepository<HistoriqueServicePublic, Long> {

    List<HistoriqueServicePublic> findByServiceIdOrderByDateActionDesc(Long serviceId);
}
