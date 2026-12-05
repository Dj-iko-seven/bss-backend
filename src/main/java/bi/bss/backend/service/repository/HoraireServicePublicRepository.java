package bi.bss.backend.service.repository;

import bi.bss.backend.service.entity.HoraireServicePublic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HoraireServicePublicRepository extends JpaRepository<HoraireServicePublic, Long> {

    List<HoraireServicePublic> findByServiceId(Long serviceId);
}
