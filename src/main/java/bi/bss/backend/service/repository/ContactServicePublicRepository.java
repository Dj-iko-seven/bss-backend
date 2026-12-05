package bi.bss.backend.service.repository;

import bi.bss.backend.service.entity.ContactServicePublic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContactServicePublicRepository extends JpaRepository<ContactServicePublic, Long> {

    List<ContactServicePublic> findByServiceId(Long serviceId);
}
