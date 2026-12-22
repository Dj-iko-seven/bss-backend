package bi.bss.backend.service.service;

import bi.bss.backend.audit.service.AuditService;
import bi.bss.backend.common.exception.ConflitException;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.document.entity.Document;
import bi.bss.backend.document.repository.DocumentRepository;
import bi.bss.backend.enums.StatutProcedure;
import bi.bss.backend.securite.security.SecuriteUtils;
import bi.bss.backend.service.dto.ServicePublicDtos;
import bi.bss.backend.service.entity.DocumentServicePublic;
import bi.bss.backend.service.entity.EtapeProcedure;
import bi.bss.backend.service.entity.ExigenceProcedure;
import bi.bss.backend.service.entity.ProcedureServicePublic;
import bi.bss.backend.service.entity.ServicePublic;
import bi.bss.backend.service.repository.DocumentServicePublicRepository;
import bi.bss.backend.service.repository.EtapeProcedureRepository;
import bi.bss.backend.service.repository.ExigenceProcedureRepository;
import bi.bss.backend.service.repository.ProcedureServicePublicRepository;
import bi.bss.backend.service.repository.ServicePublicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProcedureService {

    private final ProcedureServicePublicRepository procedureRepository;
    private final ServicePublicRepository servicePublicRepository;
    private final EtapeProcedureRepository etapeRepository;
    private final ExigenceProcedureRepository exigenceRepository;
    private final DocumentServicePublicRepository documentServiceRepository;
    private final DocumentRepository documentRepository;
    private final AuditService auditService;

    public ProcedureService(ProcedureServicePublicRepository procedureRepository,
                            ServicePublicRepository servicePublicRepository,
                            EtapeProcedureRepository etapeRepository,
                            ExigenceProcedureRepository exigenceRepository,
                            DocumentServicePublicRepository documentServiceRepository,
                            DocumentRepository documentRepository,
                            AuditService auditService) {
        this.procedureRepository = procedureRepository;
        this.servicePublicRepository = servicePublicRepository;
        this.etapeRepository = etapeRepository;
        this.exigenceRepository = exigenceRepository;
        this.documentServiceRepository = documentServiceRepository;
        this.documentRepository = documentRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ServicePublicDtos.ProcedureReponse> listerParService(Long serviceId) {
        return procedureRepository.findByServiceId(serviceId).stream().map(this::mapper).toList();
    }

    @Transactional(readOnly = true)
    public List<ServicePublicDtos.ProcedureReponse> listerPublieesParService(Long serviceId) {
        return procedureRepository.findByServiceId(serviceId).stream()
                .filter(procedure -> procedure.getStatut() == StatutProcedure.PUBLIE)
                .map(this::mapper)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ServicePublicDtos.ProcedureReponse> lister() {
        return procedureRepository.findAll().stream().map(this::mapper).toList();
    }

    @Transactional(readOnly = true)
    public List<ServicePublicDtos.ProcedureReponse> listerPubliees() {
        return procedureRepository.findAll().stream()
                .filter(procedure -> procedure.getStatut() == StatutProcedure.PUBLIE)
                .map(this::mapper)
                .toList();
    }

    @Transactional(readOnly = true)
    public ServicePublicDtos.ProcedureDetailReponse detail(Long id) {
        return detailInterne(charger(id));
    }

    @Transactional
    public ServicePublicDtos.ProcedureReponse creer(Long serviceId,
                                                    ServicePublicDtos.ProcedureRequete requete) {
        ServicePublic service = chargerService(serviceId);
        ProcedureServicePublic procedure = new ProcedureServicePublic();
        procedure.setService(service);
        appliquer(procedure, requete);
        procedure = procedureRepository.save(procedure);
        auditService.auditer(SecuriteUtils.utilisateurId(), "CREATION_PROCEDURE", "procedure_service_public",
                procedure.getId());
        return mapper(procedure);
    }

    @Transactional
    public ServicePublicDtos.ProcedureReponse modifier(Long id,
                                                       ServicePublicDtos.ProcedureRequete requete) {
        ProcedureServicePublic procedure = charger(id);
        appliquer(procedure, requete);
        procedure = procedureRepository.save(procedure);
        return mapper(procedure);
    }

    @Transactional
    public ServicePublicDtos.ProcedureReponse changerStatut(Long id, StatutProcedure statut) {
        ProcedureServicePublic procedure = charger(id);
        procedure.setStatut(statut);
        procedure = procedureRepository.save(procedure);
        return mapper(procedure);
    }

    @Transactional
    public void supprimer(Long id) {
        ProcedureServicePublic procedure = charger(id);
        documentServiceRepository.deleteAll(documentServiceRepository.findByProcedureId(id));
        exigenceRepository.deleteAll(exigenceRepository.findByProcedureId(id));
        etapeRepository.deleteAll(etapeRepository.findByProcedureIdOrderByOrdreAffichageAsc(id));
        procedureRepository.delete(procedure);
    }

    @Transactional(readOnly = true)
    public List<ServicePublicDtos.EtapeReponse> listerEtapes(Long procedureId) {
        charger(procedureId);
        return etapeRepository.findByProcedureIdOrderByOrdreAffichageAsc(procedureId).stream()
                .map(this::mapperEtape)
                .toList();
    }

    @Transactional
    public ServicePublicDtos.EtapeReponse ajouterEtape(Long procedureId,
                                                       ServicePublicDtos.EtapeRequete requete) {
        EtapeProcedure etape = new EtapeProcedure();
        etape.setProcedure(charger(procedureId));
        etape.setOrdreAffichage(requete.ordreAffichage());
        etape.setTitre(requete.titre());
        etape.setDescription(requete.description());
        return mapperEtape(etapeRepository.save(etape));
    }

    @Transactional
    public ServicePublicDtos.EtapeReponse modifierEtape(Long etapeId,
                                                        ServicePublicDtos.EtapeRequete requete) {
        EtapeProcedure etape = etapeRepository.findById(etapeId)
                .orElseThrow(() -> new RessourceNotFoundException("Etape de procedure", etapeId));
        etape.setOrdreAffichage(requete.ordreAffichage());
        etape.setTitre(requete.titre());
        etape.setDescription(requete.description());
        return mapperEtape(etapeRepository.save(etape));
    }

    @Transactional
    public void supprimerEtape(Long etapeId) {
        etapeRepository.delete(etapeRepository.findById(etapeId)
                .orElseThrow(() -> new RessourceNotFoundException("Etape de procedure", etapeId)));
    }

    @Transactional(readOnly = true)
    public List<ServicePublicDtos.ExigenceReponse> listerExigences(Long procedureId) {
        charger(procedureId);
        return exigenceRepository.findByProcedureId(procedureId).stream().map(this::mapperExigence).toList();
    }

    @Transactional
    public ServicePublicDtos.ExigenceReponse ajouterExigence(Long procedureId,
                                                             ServicePublicDtos.ExigenceRequete requete) {
        ExigenceProcedure exigence = new ExigenceProcedure();
        exigence.setProcedure(charger(procedureId));
        exigence.setLibelle(requete.libelle());
        exigence.setDescription(requete.description());
        exigence.setEstObligatoire(requete.estObligatoire() == null || requete.estObligatoire());
        return mapperExigence(exigenceRepository.save(exigence));
    }

    @Transactional
    public ServicePublicDtos.ExigenceReponse modifierExigence(Long exigenceId,
                                                              ServicePublicDtos.ExigenceRequete requete) {
        ExigenceProcedure exigence = exigenceRepository.findById(exigenceId)
                .orElseThrow(() -> new RessourceNotFoundException("Exigence de procedure", exigenceId));
        exigence.setLibelle(requete.libelle());
        exigence.setDescription(requete.description());
        exigence.setEstObligatoire(requete.estObligatoire() == null || requete.estObligatoire());
        return mapperExigence(exigenceRepository.save(exigence));
    }

    @Transactional
    public void supprimerExigence(Long exigenceId) {
        exigenceRepository.delete(exigenceRepository.findById(exigenceId)
                .orElseThrow(() -> new RessourceNotFoundException("Exigence de procedure", exigenceId)));
    }

    @Transactional(readOnly = true)
    public List<ServicePublicDtos.DocumentServiceReponse> listerDocuments(Long procedureId) {
        charger(procedureId);
        return documentServiceRepository.findByProcedureId(procedureId).stream()
                .map(this::mapperDocument)
                .toList();
    }

    @Transactional
    public ServicePublicDtos.DocumentServiceReponse ajouterDocument(
            Long procedureId, ServicePublicDtos.DocumentServiceRequete requete) {
        ProcedureServicePublic procedure = charger(procedureId);
        if (documentServiceRepository.existsByProcedureIdAndDocumentId(procedureId, requete.documentId())) {
            throw new ConflitException("Ce document est deja associe a la procedure");
        }
        DocumentServicePublic association = new DocumentServicePublic();
        association.setProcedure(procedure);
        association.setDocument(chargerDocument(requete.documentId()));
        association.setLibelle(requete.libelle());
        association.setEstObligatoire(requete.estObligatoire() == null || requete.estObligatoire());
        return mapperDocument(documentServiceRepository.save(association));
    }

    @Transactional
    public void supprimerDocument(Long associationId) {
        documentServiceRepository.delete(documentServiceRepository.findById(associationId)
                .orElseThrow(() -> new RessourceNotFoundException("Document de procedure", associationId)));
    }

    public ServicePublicDtos.ProcedureDetailReponse detailInterne(ProcedureServicePublic procedure) {
        return new ServicePublicDtos.ProcedureDetailReponse(
                mapper(procedure),
                etapeRepository.findByProcedureIdOrderByOrdreAffichageAsc(procedure.getId()).stream()
                        .map(this::mapperEtape).toList(),
                exigenceRepository.findByProcedureId(procedure.getId()).stream()
                        .map(this::mapperExigence).toList(),
                documentServiceRepository.findByProcedureId(procedure.getId()).stream()
                        .map(this::mapperDocument).toList()
        );
    }

    private void appliquer(ProcedureServicePublic procedure, ServicePublicDtos.ProcedureRequete requete) {
        procedure.setTitre(requete.titre());
        procedure.setDescription(requete.description());
        procedure.setDelaiTraitement(requete.delaiTraitement());
        procedure.setCout(requete.cout());
        if (requete.devise() != null && !requete.devise().isBlank()) {
            procedure.setDevise(requete.devise());
        }
    }

    private ProcedureServicePublic charger(Long id) {
        return procedureRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Procedure", id));
    }

    private ServicePublic chargerService(Long id) {
        return servicePublicRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Service public", id));
    }

    private Document chargerDocument(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Document", id));
    }

    @Transactional(readOnly = true)
    public ServicePublicDtos.ProcedureReponse mapper(ProcedureServicePublic procedure) {
        return new ServicePublicDtos.ProcedureReponse(
                procedure.getId(),
                procedure.getService().getId(),
                procedure.getTitre(),
                procedure.getDescription(),
                procedure.getDelaiTraitement(),
                procedure.getCout(),
                procedure.getDevise(),
                procedure.getStatut(),
                procedure.getDateCreation(),
                procedure.getDateModification()
        );
    }

    private ServicePublicDtos.EtapeReponse mapperEtape(EtapeProcedure etape) {
        return new ServicePublicDtos.EtapeReponse(etape.getId(), etape.getProcedure().getId(),
                etape.getOrdreAffichage(), etape.getTitre(), etape.getDescription());
    }

    private ServicePublicDtos.ExigenceReponse mapperExigence(ExigenceProcedure exigence) {
        return new ServicePublicDtos.ExigenceReponse(exigence.getId(), exigence.getProcedure().getId(),
                exigence.getLibelle(), exigence.getDescription(), exigence.getEstObligatoire());
    }

    private ServicePublicDtos.DocumentServiceReponse mapperDocument(DocumentServicePublic association) {
        return new ServicePublicDtos.DocumentServiceReponse(association.getId(),
                association.getProcedure().getId(), association.getDocument().getId(),
                association.getLibelle(), association.getEstObligatoire());
    }
}
