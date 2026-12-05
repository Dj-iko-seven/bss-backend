package bi.bss.backend.institution.service;

import bi.bss.backend.audit.service.AuditService;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.enums.StatutInstitution;
import bi.bss.backend.geographie.entity.Commune;
import bi.bss.backend.geographie.entity.Localisation;
import bi.bss.backend.geographie.entity.Province;
import bi.bss.backend.geographie.repository.CommuneRepository;
import bi.bss.backend.geographie.repository.LocalisationRepository;
import bi.bss.backend.geographie.repository.ProvinceRepository;
import bi.bss.backend.institution.entity.InstitutionPublique;
import bi.bss.backend.institution.repository.InstitutionPubliqueRepository;
import bi.bss.backend.securite.security.SecuriteUtils;
import bi.bss.backend.service.dto.ServicePublicDtos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class InstitutionService {

    private final InstitutionPubliqueRepository institutionRepository;
    private final ProvinceRepository provinceRepository;
    private final CommuneRepository communeRepository;
    private final LocalisationRepository localisationRepository;
    private final AuditService auditService;

    public InstitutionService(InstitutionPubliqueRepository institutionRepository,
                              ProvinceRepository provinceRepository,
                              CommuneRepository communeRepository,
                              LocalisationRepository localisationRepository,
                              AuditService auditService) {
        this.institutionRepository = institutionRepository;
        this.provinceRepository = provinceRepository;
        this.communeRepository = communeRepository;
        this.localisationRepository = localisationRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ServicePublicDtos.InstitutionReponse> listerPubliques() {
        return institutionRepository.findByStatut(StatutInstitution.ACTIF).stream()
                .filter(institution -> !Boolean.TRUE.equals(institution.getEstSupprime()))
                .map(this::mapper)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ServicePublicDtos.InstitutionReponse> listerToutes() {
        return institutionRepository.findAll().stream()
                .filter(institution -> !Boolean.TRUE.equals(institution.getEstSupprime()))
                .map(this::mapper)
                .toList();
    }

    @Transactional(readOnly = true)
    public ServicePublicDtos.InstitutionReponse consulter(Long id) {
        return mapper(charger(id));
    }

    @Transactional
    public ServicePublicDtos.InstitutionReponse creer(ServicePublicDtos.InstitutionRequete requete) {
        InstitutionPublique institution = new InstitutionPublique();
        appliquer(institution, requete);
        institution = institutionRepository.save(institution);
        auditService.auditer(SecuriteUtils.utilisateurId(), "CREATION_INSTITUTION", "institution_publique",
                institution.getId());
        return mapper(institution);
    }

    @Transactional
    public ServicePublicDtos.InstitutionReponse modifier(Long id,
                                                          ServicePublicDtos.InstitutionRequete requete) {
        InstitutionPublique institution = charger(id);
        appliquer(institution, requete);
        institution.setModifiePar(SecuriteUtils.utilisateurId());
        institution = institutionRepository.save(institution);
        auditService.auditer(SecuriteUtils.utilisateurId(), "MODIFICATION_INSTITUTION", "institution_publique",
                institution.getId());
        return mapper(institution);
    }

    @Transactional
    public void supprimer(Long id) {
        InstitutionPublique institution = charger(id);
        institution.setEstSupprime(true);
        institution.setDateSuppression(Instant.now());
        institution.setSupprimePar(SecuriteUtils.utilisateurId());
        institution.setStatut(StatutInstitution.INACTIF);
        institutionRepository.save(institution);
        auditService.auditer(SecuriteUtils.utilisateurId(), "SUPPRESSION_INSTITUTION", "institution_publique", id);
    }

    public InstitutionPublique charger(Long id) {
        return institutionRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Institution publique", id));
    }

    private void appliquer(InstitutionPublique institution, ServicePublicDtos.InstitutionRequete requete) {
        institution.setNomOfficiel(requete.nomOfficiel());
        institution.setTypeInstitution(requete.typeInstitution());
        institution.setMinistereRattachement(requete.ministereRattachement());
        institution.setAdresse(requete.adresse());
        institution.setProvince(chargerProvince(requete.provinceId()));
        institution.setCommune(chargerCommune(requete.communeId()));
        institution.setLocalisation(chargerLocalisation(requete.localisationId()));
        institution.setTelephone(requete.telephone());
        institution.setAdresseEmail(requete.adresseEmail());
        if (requete.statut() != null) {
            institution.setStatut(requete.statut());
        }
    }

    private Province chargerProvince(Long id) {
        return id == null ? null : provinceRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Province", id));
    }

    private Commune chargerCommune(Long id) {
        return id == null ? null : communeRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Commune", id));
    }

    private Localisation chargerLocalisation(Long id) {
        return id == null ? null : localisationRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Localisation", id));
    }

    private ServicePublicDtos.InstitutionReponse mapper(InstitutionPublique institution) {
        return new ServicePublicDtos.InstitutionReponse(
                institution.getId(),
                institution.getNomOfficiel(),
                institution.getTypeInstitution(),
                institution.getMinistereRattachement(),
                institution.getAdresse(),
                institution.getProvince() == null ? null : institution.getProvince().getId(),
                institution.getCommune() == null ? null : institution.getCommune().getId(),
                institution.getLocalisation() == null ? null : institution.getLocalisation().getId(),
                institution.getTelephone(),
                institution.getAdresseEmail(),
                institution.getStatut(),
                institution.getDateCreation(),
                institution.getDateModification()
        );
    }
}
