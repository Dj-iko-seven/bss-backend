package bi.bss.backend.profil.service;

import bi.bss.backend.audit.service.AuditService;
import bi.bss.backend.common.exception.AccesRefuseException;
import bi.bss.backend.common.exception.ConflitException;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.document.entity.Document;
import bi.bss.backend.document.repository.DocumentRepository;
import bi.bss.backend.geographie.entity.Colline;
import bi.bss.backend.geographie.entity.Commune;
import bi.bss.backend.geographie.entity.Province;
import bi.bss.backend.geographie.entity.Zone;
import bi.bss.backend.geographie.repository.CollineRepository;
import bi.bss.backend.geographie.repository.CommuneRepository;
import bi.bss.backend.geographie.repository.ProvinceRepository;
import bi.bss.backend.geographie.repository.ZoneRepository;
import bi.bss.backend.profil.dto.CitoyenDtos;
import bi.bss.backend.profil.entity.CompetenceUtilisateur;
import bi.bss.backend.profil.entity.ProfilCitoyen;
import bi.bss.backend.profil.entity.SpecialiteCitoyen;
import bi.bss.backend.profil.entity.SpecialiteProfessionnelle;
import bi.bss.backend.profil.repository.CompetenceUtilisateurRepository;
import bi.bss.backend.profil.repository.ProfilCitoyenRepository;
import bi.bss.backend.profil.repository.SpecialiteCitoyenRepository;
import bi.bss.backend.profil.repository.SpecialiteProfessionnelleRepository;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import bi.bss.backend.securite.security.SecuriteUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CitoyenService {

    private final ProfilCitoyenRepository profilCitoyenRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ProvinceRepository provinceRepository;
    private final CommuneRepository communeRepository;
    private final ZoneRepository zoneRepository;
    private final CollineRepository collineRepository;
    private final DocumentRepository documentRepository;
    private final CompetenceUtilisateurRepository competenceRepository;
    private final SpecialiteCitoyenRepository specialiteCitoyenRepository;
    private final SpecialiteProfessionnelleRepository specialiteProfessionnelleRepository;
    private final AuditService auditService;

    public CitoyenService(ProfilCitoyenRepository profilCitoyenRepository,
                          UtilisateurRepository utilisateurRepository,
                          ProvinceRepository provinceRepository,
                          CommuneRepository communeRepository,
                          ZoneRepository zoneRepository,
                          CollineRepository collineRepository,
                          DocumentRepository documentRepository,
                          CompetenceUtilisateurRepository competenceRepository,
                          SpecialiteCitoyenRepository specialiteCitoyenRepository,
                          SpecialiteProfessionnelleRepository specialiteProfessionnelleRepository,
                          AuditService auditService) {
        this.profilCitoyenRepository = profilCitoyenRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.provinceRepository = provinceRepository;
        this.communeRepository = communeRepository;
        this.zoneRepository = zoneRepository;
        this.collineRepository = collineRepository;
        this.documentRepository = documentRepository;
        this.competenceRepository = competenceRepository;
        this.specialiteCitoyenRepository = specialiteCitoyenRepository;
        this.specialiteProfessionnelleRepository = specialiteProfessionnelleRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public CitoyenDtos.ProfilCitoyenReponse profilCourant() {
        return mapper(chargerProfilCourant());
    }

    @Transactional
    public CitoyenDtos.ProfilCitoyenReponse mettreAJourProfil(CitoyenDtos.ProfilCitoyenRequete requete) {
        ProfilCitoyen profil = chargerProfilCourant();
        profil.setPrenom(requete.prenom());
        profil.setNom(requete.nom());
        profil.setTelephone(requete.telephone());
        profil.setDateNaissance(requete.dateNaissance());
        profil.setProvince(chargerProvince(requete.provinceId()));
        profil.setCommune(chargerCommune(requete.communeId()));
        profil.setZone(chargerZone(requete.zoneId()));
        profil.setColline(chargerColline(requete.collineId()));
        profil.setDocumentPhotoProfil(chargerDocument(requete.documentPhotoProfilId()));
        profil = profilCitoyenRepository.save(profil);
        auditService.auditer(profil.getUtilisateur(), "MISE_A_JOUR_PROFIL_CITOYEN", "profil_citoyen", profil.getId());
        return mapper(profil);
    }

    @Transactional
    public CitoyenDtos.ProfilCitoyenReponse mettreAJourLocalisation(
            CitoyenDtos.LocalisationCitoyenRequete requete) {
        ProfilCitoyen profil = chargerProfilCourant();
        profil.setProvince(chargerProvince(requete.provinceId()));
        profil.setCommune(chargerCommune(requete.communeId()));
        profil.setZone(chargerZone(requete.zoneId()));
        profil.setColline(chargerColline(requete.collineId()));
        profil = profilCitoyenRepository.save(profil);
        return mapper(profil);
    }

    @Transactional(readOnly = true)
    public List<CitoyenDtos.CompetenceReponse> listerCompetences() {
        Long utilisateurId = SecuriteUtils.utilisateurId();
        return competenceRepository.findByUtilisateurId(utilisateurId).stream()
                .map(competence -> new CitoyenDtos.CompetenceReponse(competence.getId(),
                        competence.getLibelle(), competence.getNiveau()))
                .toList();
    }

    @Transactional
    public CitoyenDtos.CompetenceReponse ajouterCompetence(CitoyenDtos.CompetenceRequete requete) {
        Utilisateur utilisateur = utilisateurCourant();
        CompetenceUtilisateur competence = new CompetenceUtilisateur();
        competence.setUtilisateur(utilisateur);
        competence.setLibelle(requete.libelle());
        competence.setNiveau(requete.niveau());
        competence = competenceRepository.save(competence);
        return new CitoyenDtos.CompetenceReponse(competence.getId(), competence.getLibelle(),
                competence.getNiveau());
    }

    @Transactional
    public CitoyenDtos.CompetenceReponse modifierCompetence(Long id, CitoyenDtos.CompetenceRequete requete) {
        CompetenceUtilisateur competence = chargerCompetence(id);
        competence.setLibelle(requete.libelle());
        competence.setNiveau(requete.niveau());
        competence = competenceRepository.save(competence);
        return new CitoyenDtos.CompetenceReponse(competence.getId(), competence.getLibelle(),
                competence.getNiveau());
    }

    @Transactional
    public void supprimerCompetence(Long id) {
        competenceRepository.delete(chargerCompetence(id));
    }

    @Transactional(readOnly = true)
    public List<CitoyenDtos.SpecialiteReponse> listerSpecialites() {
        ProfilCitoyen profil = chargerProfilCourant();
        return specialiteCitoyenRepository.findByProfilCitoyenId(profil.getId()).stream()
                .map(association -> new CitoyenDtos.SpecialiteReponse(association.getId(),
                        association.getSpecialite().getId(), association.getSpecialite().getLibelle()))
                .toList();
    }

    @Transactional
    public CitoyenDtos.SpecialiteReponse ajouterSpecialite(CitoyenDtos.SpecialiteRequete requete) {
        ProfilCitoyen profil = chargerProfilCourant();
        SpecialiteProfessionnelle specialite = specialiteProfessionnelleRepository
                .findById(requete.specialiteId())
                .orElseThrow(() -> new RessourceNotFoundException("Specialite", requete.specialiteId()));
        boolean dejaAssociee = specialiteCitoyenRepository.findByProfilCitoyenId(profil.getId()).stream()
                .anyMatch(association -> association.getSpecialite().getId().equals(specialite.getId()));
        if (dejaAssociee) {
            throw new ConflitException("Cette specialite est deja associee au profil");
        }
        SpecialiteCitoyen association = new SpecialiteCitoyen();
        association.setProfilCitoyen(profil);
        association.setSpecialite(specialite);
        association = specialiteCitoyenRepository.save(association);
        return new CitoyenDtos.SpecialiteReponse(association.getId(), specialite.getId(), specialite.getLibelle());
    }

    @Transactional
    public void supprimerSpecialite(Long id) {
        ProfilCitoyen profil = chargerProfilCourant();
        SpecialiteCitoyen association = specialiteCitoyenRepository.findById(id)
                .filter(a -> a.getProfilCitoyen().getId().equals(profil.getId()))
                .orElseThrow(() -> new RessourceNotFoundException("Specialite du citoyen", id));
        specialiteCitoyenRepository.delete(association);
    }

    @Transactional(readOnly = true)
    public List<CitoyenDtos.ProfilCitoyenReponse> listerProfils() {
        return profilCitoyenRepository.findAll().stream().map(this::mapper).toList();
    }

    @Transactional(readOnly = true)
    public CitoyenDtos.ProfilCitoyenReponse consulter(Long id) {
        return mapper(profilCitoyenRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Profil citoyen", id)));
    }

    @Transactional(readOnly = true)
    public List<CitoyenDtos.SpecialiteProfessionnelleReponse> listerSpecialitesProfessionnelles() {
        return specialiteProfessionnelleRepository.findAll().stream()
                .map(specialite -> new CitoyenDtos.SpecialiteProfessionnelleReponse(specialite.getId(),
                        specialite.getLibelle(), specialite.getDescription()))
                .toList();
    }

    @Transactional
    public CitoyenDtos.SpecialiteProfessionnelleReponse creerSpecialiteProfessionnelle(
            CitoyenDtos.SpecialiteProfessionnelleRequete requete) {
        SpecialiteProfessionnelle specialite = new SpecialiteProfessionnelle();
        specialite.setLibelle(requete.libelle());
        specialite.setDescription(requete.description());
        specialite = specialiteProfessionnelleRepository.save(specialite);
        return new CitoyenDtos.SpecialiteProfessionnelleReponse(specialite.getId(), specialite.getLibelle(),
                specialite.getDescription());
    }

    private ProfilCitoyen chargerProfilCourant() {
        return profilCitoyenRepository.findByUtilisateurId(SecuriteUtils.utilisateurId())
                .orElseThrow(() -> new RessourceNotFoundException("Profil citoyen de l'utilisateur courant"));
    }

    private CompetenceUtilisateur chargerCompetence(Long id) {
        return competenceRepository.findById(id)
                .filter(competence -> competence.getUtilisateur().getId()
                        .equals(SecuriteUtils.utilisateurId()))
                .orElseThrow(() -> new AccesRefuseException("Cette competence ne vous appartient pas"));
    }

    private Utilisateur utilisateurCourant() {
        return utilisateurRepository.findById(SecuriteUtils.utilisateurId())
                .orElseThrow(() -> new RessourceNotFoundException("Utilisateur", SecuriteUtils.utilisateurId()));
    }

    private Province chargerProvince(Long id) {
        return id == null ? null : provinceRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Province", id));
    }

    private Commune chargerCommune(Long id) {
        return id == null ? null : communeRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Commune", id));
    }

    private Zone chargerZone(Long id) {
        return id == null ? null : zoneRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Zone", id));
    }

    private Colline chargerColline(Long id) {
        return id == null ? null : collineRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Colline", id));
    }

    private Document chargerDocument(Long id) {
        return id == null ? null : documentRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Document", id));
    }

    private CitoyenDtos.ProfilCitoyenReponse mapper(ProfilCitoyen profil) {
        return new CitoyenDtos.ProfilCitoyenReponse(
                profil.getId(),
                profil.getUtilisateur().getId(),
                profil.getUtilisateur().getAdresseEmail(),
                profil.getPrenom(),
                profil.getNom(),
                profil.getTelephone(),
                profil.getDateNaissance(),
                profil.getProvince() == null ? null : profil.getProvince().getId(),
                profil.getCommune() == null ? null : profil.getCommune().getId(),
                profil.getZone() == null ? null : profil.getZone().getId(),
                profil.getColline() == null ? null : profil.getColline().getId(),
                profil.getDocumentPhotoProfil() == null ? null : profil.getDocumentPhotoProfil().getId(),
                profil.getDateCreation(),
                profil.getDateModification()
        );
    }
}
