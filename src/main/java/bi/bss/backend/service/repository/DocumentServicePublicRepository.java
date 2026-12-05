package bi.bss.backend.service.repository;

import bi.bss.backend.service.entity.DocumentServicePublic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentServicePublicRepository extends JpaRepository<DocumentServicePublic, Long> {

    List<DocumentServicePublic> findByProcedureId(Long procedureId);

    boolean existsByProcedureIdAndDocumentId(Long procedureId, Long documentId);
}
