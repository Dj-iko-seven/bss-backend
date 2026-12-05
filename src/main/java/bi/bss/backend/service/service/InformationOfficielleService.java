package bi.bss.backend.service.service;

import bi.bss.backend.audit.service.AuditService;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.enums.StatutCms;
import bi.bss.backend.institution.entity.InstitutionPublique;
import bi.bss.backend.institution.repository.InstitutionPubliqueRepository;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import bi.bss.backend.securite.security.SecuriteUtils;
import bi.bss.backend.service.dto.ServicePublicDtos;
import bi.bss.backend.service.entity.InformationOfficielle;
import bi.bss.backend.service.repository.InformationOfficielleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class InformationOfficielleService {

    private final InformationOfficielleRepository informationRepository;
    private final InstitutionPubliqueRepository institutionRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final AuditService auditService;

    public InformationOfficielleService(InformationOfficielleRepository informationRepository,
                                        InstitutionPubliqueRepository institutionRepository,
                                        UtilisateurRepository utilisateurRepository,
                                        AuditService auditService) {
        this.informationRepository = informationRepository;
        this.institutionRepository = institutionRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ServicePublicDtos.InformationReponse> listerPubliees(Long institutionId) {
        List<InformationOfficielle> informations = institutionId == null
                ? informationRepository.findByStatut(StatutCms.PUBLIE)
                : informationRepository.findByInstitutionId(institutionId);
        return informations.stream()
                .filter(information -> information.getStatut() == StatutCms.PUBLIE)
                .map(this::mapper)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ServicePublicDtos.InformationReponse> listerToutes() {
        return informationRepository.findAll().stream().map(this::mapper).toList();
    }

    @Transactional(readOnly = true)
    public ServicePublicDtos.InformationReponse consulter(Long id) {
        return mapper(charger(id));
    }

    @Transactional
    public ServicePublicDtos.InformationReponse creer(ServicePublicDtos.InformationRequete requete) {
        InformationOfficielle information = new InformationOfficielle();
        appliquer(information, requete);
        information.setAuteurUtilisateur(utilisateurCourant());
        information = informationRepository.save(information);
        auditService.auditer(SecuriteUtils.utilisateurId(), "CREATION_INFORMATION_OFFICIELLE",
                "information_officielle", information.getId());
        return mapper(information);
    }

    @Transactional
    public ServicePublicDtos.InformationReponse modifier(Long id,
                                                         ServicePublicDtos.InformationRequete requete) {
        InformationOfficielle information = charger(id);
        appliquer(information, requete);
        information = informationRepository.save(information);
        return mapper(information);
    }

    @Transactional
    public ServicePublicDtos.InformationReponse changerStatut(Long id, StatutCms statut) {
        InformationOfficielle information = charger(id);
        information.setStatut(statut);
        if (statut == StatutCms.PUBLIE && information.getDatePublication() == null) {
            information.setDatePublication(Instant.now());
        }
        information = informationRepository.save(information);
        return mapper(information);
    }

    @Transactional
    public void supprimer(Long id) {
        informationRepository.delete(charger(id));
    }

    private void appliquer(InformationOfficielle information, ServicePublicDtos.InformationRequete requete) {
        information.setInstitution(chargerInstitution(requete.institutionId()));
        information.setTitre(requete.titre());
        information.setContenu(requete.contenu());
        information.setTypeInformation(requete.typeInformation());
        if (requete.statut() != null) {
            information.setStatut(requete.statut());
            if (requete.statut() == StatutCms.PUBLIE && information.getDatePublication() == null) {
                information.setDatePublication(Instant.now());
            }
        }
    }

    private InformationOfficielle charger(Long id) {
        return informationRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Information officielle", id));
    }

    private InstitutionPublique chargerInstitution(Long id) {
        return institutionRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Institution publique", id));
    }

    private Utilisateur utilisateurCourant() {
        return utilisateurRepository.findById(SecuriteUtils.utilisateurId())
                .orElseThrow(() -> new RessourceNotFoundException("Utilisateur", SecuriteUtils.utilisateurId()));
    }

    private ServicePublicDtos.InformationReponse mapper(InformationOfficielle information) {
        return new ServicePublicDtos.InformationReponse(
                information.getId(),
                information.getInstitution().getId(),
                information.getInstitution().getNomOfficiel(),
                information.getTitre(),
                information.getContenu(),
                information.getTypeInformation(),
                information.getDatePublication(),
                information.getStatut(),
                information.getAuteurUtilisateur() == null ? null : information.getAuteurUtilisateur().getId(),
                information.getDateCreation(),
                information.getDateModification()
        );
    }
}
