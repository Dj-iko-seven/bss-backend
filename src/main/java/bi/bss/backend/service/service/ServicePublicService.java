package bi.bss.backend.service.service;

import bi.bss.backend.audit.service.AuditService;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.enums.StatutServicePublic;
import bi.bss.backend.geographie.entity.Localisation;
import bi.bss.backend.geographie.repository.LocalisationRepository;
import bi.bss.backend.institution.entity.InstitutionPublique;
import bi.bss.backend.institution.repository.InstitutionPubliqueRepository;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import bi.bss.backend.securite.security.SecuriteUtils;
import bi.bss.backend.service.dto.ServicePublicDtos;
import bi.bss.backend.service.entity.CategorieServicePublic;
import bi.bss.backend.service.entity.ContactServicePublic;
import bi.bss.backend.service.entity.HistoriqueServicePublic;
import bi.bss.backend.service.entity.HoraireServicePublic;
import bi.bss.backend.service.entity.ProcedureServicePublic;
import bi.bss.backend.service.entity.ServicePublic;
import bi.bss.backend.service.repository.CategorieServicePublicRepository;
import bi.bss.backend.service.repository.ContactServicePublicRepository;
import bi.bss.backend.service.repository.HistoriqueServicePublicRepository;
import bi.bss.backend.service.repository.HoraireServicePublicRepository;
import bi.bss.backend.service.repository.ProcedureServicePublicRepository;
import bi.bss.backend.service.repository.ServicePublicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
public class ServicePublicService {

    private final ServicePublicRepository serviceRepository;
    private final InstitutionPubliqueRepository institutionRepository;
    private final CategorieServicePublicRepository categorieRepository;
    private final LocalisationRepository localisationRepository;
    private final HoraireServicePublicRepository horaireRepository;
    private final ContactServicePublicRepository contactRepository;
    private final HistoriqueServicePublicRepository historiqueRepository;
    private final ProcedureServicePublicRepository procedureRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ProcedureService procedureService;
    private final AuditService auditService;

    public ServicePublicService(ServicePublicRepository serviceRepository,
                                InstitutionPubliqueRepository institutionRepository,
                                CategorieServicePublicRepository categorieRepository,
                                LocalisationRepository localisationRepository,
                                HoraireServicePublicRepository horaireRepository,
                                ContactServicePublicRepository contactRepository,
                                HistoriqueServicePublicRepository historiqueRepository,
                                ProcedureServicePublicRepository procedureRepository,
                                UtilisateurRepository utilisateurRepository,
                                ProcedureService procedureService,
                                AuditService auditService) {
        this.serviceRepository = serviceRepository;
        this.institutionRepository = institutionRepository;
        this.categorieRepository = categorieRepository;
        this.localisationRepository = localisationRepository;
        this.horaireRepository = horaireRepository;
        this.contactRepository = contactRepository;
        this.historiqueRepository = historiqueRepository;
        this.procedureRepository = procedureRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.procedureService = procedureService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ServicePublicDtos.ServiceReponse> listerPublies(Long institutionId, Long categorieId,
                                                                String recherche) {
        String terme = recherche == null ? null : recherche.trim().toLowerCase(Locale.ROOT);
        return serviceRepository.findByStatut(StatutServicePublic.PUBLIE).stream()
                .filter(service -> !Boolean.TRUE.equals(service.getEstSupprime()))
                .filter(service -> institutionId == null
                        || service.getInstitution().getId().equals(institutionId))
                .filter(service -> categorieId == null
                        || (service.getCategorie() != null && service.getCategorie().getId().equals(categorieId)))
                .filter(service -> terme == null || terme.isBlank()
                        || contient(service.getNom(), terme) || contient(service.getDescription(), terme))
                .map(this::mapper)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ServicePublicDtos.ServiceReponse> listerTous() {
        return serviceRepository.findAll().stream()
                .filter(service -> !Boolean.TRUE.equals(service.getEstSupprime()))
                .map(this::mapper)
                .toList();
    }

    @Transactional(readOnly = true)
    public ServicePublicDtos.ServiceDetailReponse detailPublic(Long id) {
        ServicePublic service = charger(id);
        if (service.getStatut() != StatutServicePublic.PUBLIE || Boolean.TRUE.equals(service.getEstSupprime())) {
            throw new RessourceNotFoundException("Service public", id);
        }
        return construireDetail(service, true);
    }

    @Transactional(readOnly = true)
    public ServicePublicDtos.ServiceDetailReponse detailAdmin(Long id) {
        return construireDetail(charger(id), false);
    }

    @Transactional(readOnly = true)
    public ServicePublicDtos.ServiceReponse consulter(Long id) {
        return mapper(charger(id));
    }

    @Transactional
    public ServicePublicDtos.ServiceReponse creer(ServicePublicDtos.ServiceRequete requete) {
        ServicePublic service = new ServicePublic();
        appliquer(service, requete);
        service.setCreePar(SecuriteUtils.utilisateurId());
        service = serviceRepository.save(service);
        journaliser(service, "CREATION");
        auditService.auditer(SecuriteUtils.utilisateurId(), "CREATION_SERVICE_PUBLIC", "service_public",
                service.getId());
        return mapper(service);
    }

    @Transactional
    public ServicePublicDtos.ServiceReponse modifier(Long id, ServicePublicDtos.ServiceRequete requete) {
        ServicePublic service = charger(id);
        appliquer(service, requete);
        service.setModifiePar(SecuriteUtils.utilisateurId());
        service = serviceRepository.save(service);
        journaliser(service, "MODIFICATION");
        return mapper(service);
    }

    @Transactional
    public ServicePublicDtos.ServiceReponse changerStatut(Long id, StatutServicePublic statut) {
        ServicePublic service = charger(id);
        service.setStatut(statut);
        if (statut == StatutServicePublic.PUBLIE && service.getDatePublication() == null) {
            service.setDatePublication(Instant.now());
        }
        service.setModifiePar(SecuriteUtils.utilisateurId());
        service = serviceRepository.save(service);
        journaliser(service, "CHANGEMENT_STATUT_" + statut.name());
        return mapper(service);
    }

    @Transactional
    public void supprimer(Long id) {
        ServicePublic service = charger(id);
        service.setEstSupprime(true);
        service.setDateSuppression(Instant.now());
        service.setSupprimePar(SecuriteUtils.utilisateurId());
        service.setStatut(StatutServicePublic.ARCHIVE);
        serviceRepository.save(service);
        journaliser(service, "SUPPRESSION");
    }

    @Transactional(readOnly = true)
    public List<ServicePublicDtos.CategorieReponse> listerCategories() {
        return categorieRepository.findAll().stream().map(this::mapperCategorie).toList();
    }

    @Transactional
    public ServicePublicDtos.CategorieReponse creerCategorie(ServicePublicDtos.CategorieRequete requete) {
        CategorieServicePublic categorie = new CategorieServicePublic();
        categorie.setCode(requete.code());
        categorie.setLibelle(requete.libelle());
        categorie.setDescription(requete.description());
        return mapperCategorie(categorieRepository.save(categorie));
    }

    @Transactional(readOnly = true)
    public List<ServicePublicDtos.HoraireReponse> listerHoraires(Long serviceId) {
        charger(serviceId);
        return horaireRepository.findByServiceId(serviceId).stream().map(this::mapperHoraire).toList();
    }

    @Transactional
    public ServicePublicDtos.HoraireReponse ajouterHoraire(Long serviceId,
                                                          ServicePublicDtos.HoraireRequete requete) {
        HoraireServicePublic horaire = new HoraireServicePublic();
        horaire.setService(charger(serviceId));
        appliquerHoraire(horaire, requete);
        return mapperHoraire(horaireRepository.save(horaire));
    }

    @Transactional
    public ServicePublicDtos.HoraireReponse modifierHoraire(Long horaireId,
                                                           ServicePublicDtos.HoraireRequete requete) {
        HoraireServicePublic horaire = horaireRepository.findById(horaireId)
                .orElseThrow(() -> new RessourceNotFoundException("Horaire", horaireId));
        appliquerHoraire(horaire, requete);
        return mapperHoraire(horaireRepository.save(horaire));
    }

    @Transactional
    public void supprimerHoraire(Long horaireId) {
        horaireRepository.delete(horaireRepository.findById(horaireId)
                .orElseThrow(() -> new RessourceNotFoundException("Horaire", horaireId)));
    }

    @Transactional(readOnly = true)
    public List<ServicePublicDtos.ContactReponse> listerContacts(Long serviceId) {
        charger(serviceId);
        return contactRepository.findByServiceId(serviceId).stream().map(this::mapperContact).toList();
    }

    @Transactional
    public ServicePublicDtos.ContactReponse ajouterContact(Long serviceId,
                                                          ServicePublicDtos.ContactRequete requete) {
        ContactServicePublic contact = new ContactServicePublic();
        contact.setService(charger(serviceId));
        contact.setTypeContact(requete.typeContact());
        contact.setValeur(requete.valeur());
        return mapperContact(contactRepository.save(contact));
    }

    @Transactional
    public ServicePublicDtos.ContactReponse modifierContact(Long contactId,
                                                           ServicePublicDtos.ContactRequete requete) {
        ContactServicePublic contact = contactRepository.findById(contactId)
                .orElseThrow(() -> new RessourceNotFoundException("Contact", contactId));
        contact.setTypeContact(requete.typeContact());
        contact.setValeur(requete.valeur());
        return mapperContact(contactRepository.save(contact));
    }

    @Transactional
    public void supprimerContact(Long contactId) {
        contactRepository.delete(contactRepository.findById(contactId)
                .orElseThrow(() -> new RessourceNotFoundException("Contact", contactId)));
    }

    public ServicePublic charger(Long id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Service public", id));
    }

    private ServicePublicDtos.ServiceDetailReponse construireDetail(ServicePublic service, boolean publiesSeulement) {
        List<ProcedureServicePublic> procedures = procedureRepository.findByServiceId(service.getId());
        List<ServicePublicDtos.ProcedureDetailReponse> details = procedures.stream()
                .filter(procedure -> !publiesSeulement
                        || procedure.getStatut() == bi.bss.backend.enums.StatutProcedure.PUBLIE)
                .map(procedureService::detailInterne)
                .toList();
        return new ServicePublicDtos.ServiceDetailReponse(
                mapper(service),
                details,
                horaireRepository.findByServiceId(service.getId()).stream().map(this::mapperHoraire).toList(),
                contactRepository.findByServiceId(service.getId()).stream().map(this::mapperContact).toList()
        );
    }

    private void appliquer(ServicePublic service, ServicePublicDtos.ServiceRequete requete) {
        InstitutionPublique institution = institutionRepository.findById(requete.institutionId())
                .orElseThrow(() -> new RessourceNotFoundException("Institution publique", requete.institutionId()));
        service.setInstitution(institution);
        service.setCategorie(requete.categorieId() == null ? null
                : categorieRepository.findById(requete.categorieId())
                .orElseThrow(() -> new RessourceNotFoundException("Categorie", requete.categorieId())));
        service.setNom(requete.nom());
        service.setDescription(requete.description());
        service.setConditionsAcces(requete.conditionsAcces());
        service.setCout(requete.cout());
        if (requete.devise() != null && !requete.devise().isBlank()) {
            service.setDevise(requete.devise());
        }
        service.setLocalisation(requete.localisationId() == null ? null
                : localisationRepository.findById(requete.localisationId())
                .orElseThrow(() -> new RessourceNotFoundException("Localisation", requete.localisationId())));
        service.setLienOfficiel(requete.lienOfficiel());
    }

    private void appliquerHoraire(HoraireServicePublic horaire, ServicePublicDtos.HoraireRequete requete) {
        horaire.setJour(requete.jour());
        horaire.setHeureOuverture(requete.heureOuverture());
        horaire.setHeureFermeture(requete.heureFermeture());
        horaire.setEstFerme(requete.estFerme() != null && requete.estFerme());
    }

    private void journaliser(ServicePublic service, String action) {
        HistoriqueServicePublic historique = new HistoriqueServicePublic();
        historique.setService(service);
        historique.setAction(action);
        Utilisateur utilisateur = utilisateurRepository.findById(SecuriteUtils.utilisateurId()).orElse(null);
        historique.setUtilisateur(utilisateur);
        historiqueRepository.save(historique);
    }

    private boolean contient(String valeur, String terme) {
        return valeur != null && valeur.toLowerCase(Locale.ROOT).contains(terme);
    }

    private ServicePublicDtos.ServiceReponse mapper(ServicePublic service) {
        return new ServicePublicDtos.ServiceReponse(
                service.getId(),
                service.getInstitution().getId(),
                service.getInstitution().getNomOfficiel(),
                service.getCategorie() == null ? null : service.getCategorie().getId(),
                service.getCategorie() == null ? null : service.getCategorie().getLibelle(),
                service.getNom(),
                service.getDescription(),
                service.getConditionsAcces(),
                service.getCout(),
                service.getDevise(),
                service.getLocalisation() == null ? null : service.getLocalisation().getId(),
                service.getLienOfficiel(),
                service.getStatut(),
                service.getDatePublication(),
                service.getDateCreation(),
                service.getDateModification()
        );
    }

    private ServicePublicDtos.CategorieReponse mapperCategorie(CategorieServicePublic categorie) {
        return new ServicePublicDtos.CategorieReponse(categorie.getId(), categorie.getCode(),
                categorie.getLibelle(), categorie.getDescription());
    }

    private ServicePublicDtos.HoraireReponse mapperHoraire(HoraireServicePublic horaire) {
        return new ServicePublicDtos.HoraireReponse(horaire.getId(), horaire.getService().getId(),
                horaire.getJour(), horaire.getHeureOuverture(), horaire.getHeureFermeture(),
                horaire.getEstFerme());
    }

    private ServicePublicDtos.ContactReponse mapperContact(ContactServicePublic contact) {
        return new ServicePublicDtos.ContactReponse(contact.getId(), contact.getService().getId(),
                contact.getTypeContact(), contact.getValeur());
    }
}
