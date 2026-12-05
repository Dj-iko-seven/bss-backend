package bi.bss.backend.document.service;

import bi.bss.backend.audit.service.AuditService;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.document.dto.DocumentDtos;
import bi.bss.backend.document.entity.RegleAccesDocument;
import bi.bss.backend.document.entity.TypeDocument;
import bi.bss.backend.document.repository.RegleAccesDocumentRepository;
import bi.bss.backend.document.repository.TypeDocumentRepository;
import bi.bss.backend.institution.entity.InstitutionPublique;
import bi.bss.backend.institution.repository.InstitutionPubliqueRepository;
import bi.bss.backend.securite.entity.Role;
import bi.bss.backend.securite.repository.RoleRepository;
import bi.bss.backend.securite.security.SecuriteUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RegleAccesDocumentService {

    private final RegleAccesDocumentRepository regleRepository;
    private final TypeDocumentRepository typeDocumentRepository;
    private final RoleRepository roleRepository;
    private final InstitutionPubliqueRepository institutionRepository;
    private final AuditService auditService;

    public RegleAccesDocumentService(RegleAccesDocumentRepository regleRepository,
                                     TypeDocumentRepository typeDocumentRepository,
                                     RoleRepository roleRepository,
                                     InstitutionPubliqueRepository institutionRepository,
                                     AuditService auditService) {
        this.regleRepository = regleRepository;
        this.typeDocumentRepository = typeDocumentRepository;
        this.roleRepository = roleRepository;
        this.institutionRepository = institutionRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<DocumentDtos.RegleAccesReponse> lister() {
        return regleRepository.findAll().stream().map(this::mapper).toList();
    }

    @Transactional(readOnly = true)
    public List<DocumentDtos.RegleAccesReponse> listerParTypeEtRole(Long typeDocumentId, Long roleId) {
        return regleRepository.findByTypeDocumentIdAndRoleId(typeDocumentId, roleId).stream()
                .map(this::mapper).toList();
    }

    @Transactional
    public DocumentDtos.RegleAccesReponse creer(DocumentDtos.RegleAccesRequete requete) {
        RegleAccesDocument regle = new RegleAccesDocument();
        regle.setTypeDocument(typeDocumentRepository.findById(requete.typeDocumentId())
                .orElseThrow(() -> new RessourceNotFoundException("Type de document", requete.typeDocumentId())));
        regle.setRole(roleRepository.findById(requete.roleId())
                .orElseThrow(() -> new RessourceNotFoundException("Role", requete.roleId())));
        regle.setInstitution(requete.institutionId() == null ? null
                : institutionRepository.findById(requete.institutionId())
                .orElseThrow(() -> new RessourceNotFoundException("Institution publique", requete.institutionId())));
        regle.setAction(requete.action());
        regle.setEstAutorise(requete.estAutorise() == null || requete.estAutorise());
        regle = regleRepository.save(regle);
        auditService.auditer(SecuriteUtils.utilisateurId(), "CREATION_REGLE_ACCES_DOCUMENT",
                "regle_acces_document", regle.getId());
        return mapper(regle);
    }

    @Transactional
    public void supprimer(Long id) {
        regleRepository.delete(regleRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Regle d'acces document", id)));
    }

    private DocumentDtos.RegleAccesReponse mapper(RegleAccesDocument regle) {
        return new DocumentDtos.RegleAccesReponse(regle.getId(), regle.getTypeDocument().getId(),
                regle.getRole().getId(), regle.getRole().getCode(),
                regle.getInstitution() == null ? null : regle.getInstitution().getId(),
                regle.getAction(), regle.getEstAutorise());
    }
}
