package bi.bss.backend.service.repository;

import bi.bss.backend.service.entity.CategorieServicePublic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategorieServicePublicRepository extends JpaRepository<CategorieServicePublic, Long> {

    Optional<CategorieServicePublic> findByCode(String code);
}
