package bi.bss.backend.administrateur.service;

import bi.bss.backend.administrateur.dto.AdministrateurPublicDtos;
import bi.bss.backend.administrateur.entity.DecisionAdministrateurPublic;
import bi.bss.backend.administrateur.entity.DemandeAdministrateurPublic;
import bi.bss.backend.administrateur.entity.DocumentDemandeAdministrateurPublic;
import bi.bss.backend.administrateur.entity.ProfilAdministrateurPublic;
import bi.bss.backend.administrateur.entity.VerificationAdministrateurPublic;
import bi.bss.backend.administrateur.repository.DecisionAdministrateurPublicRepository;
import bi.bss.backend.administrateur.repository.DemandeAdministrateurPublicRepository;
import bi.bss.backend.administrateur.repository.DocumentDemandeAdministrateurPublicRepository;
import bi.bss.backend.administrateur.repository.ProfilAdministrateurPublicRepository;
import bi.bss.backend.administrateur.repository.VerificationAdministrateurPublicRepository;
import bi.bss.backend.audit.service.AuditService;
import bi.bss.backend.common.exception.AccesRefuseException;
import bi.bss.backend.common.exception.ConflitException;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.document.entity.Document;
import bi.bss.backend.document.repository.DocumentRepository;
import bi.bss.backend.enums.CodeRole;
import bi.bss.backend.enums.DecisionDemandeAdminPublic;
import bi.bss.backend.enums.StatutDemandeAdminPublic;
import bi.bss.backend.geographie.repository.CommuneRepository;
import bi.bss.backend.geographie.repository.ProvinceRepository;
import bi.bss.backend.institution.entity.InstitutionPublique;
import bi.bss.backend.institution.repository.InstitutionPubliqueRepository;
import bi.bss.backend.notification.service.NotificationService;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import bi.bss.backend.securite.security.SecuriteUtils;
import bi.bss.backend.securite.service.AuthService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdministrateurPublicService {

    private final DemandeAdministrateurPublicRepository demandeRepository;
    private final VerificationAdministrateurPublicRepository verificationRepository;
    private final DecisionAdministrateurPublicRepository decisionRepository;
    private final DocumentDemandeAdministrateurPublicRepository documentDemandeRepository;
    private final ProfilAdministrateurPublicRepository profilRepository;
    private final InstitutionPubliqueRepository institutionRepository;
    private final ProvinceRepository provinceRepository;
    private final CommuneRepository communeRepository;
    private final DocumentRepository documentRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final AuthService authService;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public AdministrateurPublicService(DemandeAdministrateurPublicRepository demandeRepository,
                                       VerificationAdministrateurPublicRepository verificationRepository,
                                       DecisionAdministrateurPublicRepository decisionRepository,
                                       DocumentDemandeAdministrateurPublicRepository documentDemandeRepository,
                                       ProfilAdministrateurPublicRepository profilRepository,
                                       InstitutionPubliqueRepository institutionRepository,
                                       ProvinceRepository provinceRepository,
                                       CommuneRepository communeRepository,
                                       DocumentRepository documentRepository,
                                       UtilisateurRepository utilisateurRepository,
                                       AuthService authService,
                                       NotificationService notificationService,
                                       AuditService auditService) {
        this.demandeRepository = demandeRepository;
        this.verificationRepository = verificationRepository;
        this.decisionRepository = decisionRepository;
        this.documentDemandeRepository = documentDemandeRepository;
        this.profilRepository = profilRepository;
        this.institutionRepository = institutionRepository;
        this.provinceRepository = provinceRepository;
        this.communeRepository = communeRepository;
        this.documentRepository = documentRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.authService = authService;
        this.notificationService = notificationService;
        this.auditService = auditService;
    }

    @Transactional
    public AdministrateurPublicDtos.DemandeReponse soumettre(
            AdministrateurPublicDtos.DemandeRequete requete) {
        Utilisateur utilisateur = utilisateurCourant();
        if (profilRepository.existsByUtilisateurId(utilisateur.getId())) {
            throw new ConflitException("Vous etes deja administrateur public");
        }
        boolean demandeEnCours = demandeRepository.findByUtilisateurId(utilisateur.getId()).stream()
                .anyMatch(demande -> demande.getStatut() == StatutDemandeAdminPublic.EN_ATTENTE
                        || demande.getStatut() == StatutDemandeAdminPublic.EN_EXAMEN
                        || demande.getStatut() == StatutDemandeAdminPublic.APPROUVEE);
        if (demandeEnCours) {
            throw new ConflitException("Une demande est deja en cours");
        }
        DemandeAdministrateurPublic demande = new DemandeAdministrateurPublic();
        demande.setUtilisateur(utilisateur);
        demande.setInstitution(chargerInstitution(requete.institutionId()));
        demande.setMinistereRattachement(requete.ministereRattachement());
        demande.setCategorieInstitution(requete.categorieInstitution());
        demande.setAdresseInstitution(requete.adresseInstitution());
        demande.setProvince(requete.provinceId() == null ? null : provinceRepository.findById(requete.provinceId())
                .orElseThrow(() -> new RessourceNotFoundException("Province", requete.provinceId())));
        demande.setCommune(requete.communeId() == null ? null : communeRepository.findById(requete.communeId())
                .orElseThrow(() -> new RessourceNotFoundException("Commune", requete.communeId())));
        demande.setFonction(requete.fonction());
        demande.setServiceDepartement(requete.serviceDepartement());
        demande.setTelephoneProfessionnel(requete.telephoneProfessionnel());
        demande.setEmailProfessionnel(requete.emailProfessionnel());
        demande.setResponsabilites(requete.responsabilites());
        demande.setStatut(StatutDemandeAdminPublic.EN_ATTENTE);
        demande.setCreePar(utilisateur.getId());
        demande = demandeRepository.save(demande);
        if (requete.documentsJustificatifs() != null) {
            for (AdministrateurPublicDtos.DocumentDemandeRequete docReq : requete.documentsJustificatifs()) {
                if (docReq == null || docReq.documentId() == null) continue;
                if (documentDemandeRepository.existsByDemandeIdAndDocumentId(demande.getId(), docReq.documentId())) continue;
                DocumentDemandeAdministrateurPublic document = new DocumentDemandeAdministrateurPublic();
                document.setDemande(demande);
                document.setDocument(chargerDocument(docReq.documentId()));
                document.setTypeJustificatif(docReq.typeJustificatif());
                documentDemandeRepository.save(document);
            }
        }
        auditService.auditer(utilisateur, "SOUMISSION_DEMANDE_PUBLIC_AGENT",
                "demande_administrateur_public", demande.getId());
        return mapperDemande(demande);
    }

    @Transactional(readOnly = true)
    public List<AdministrateurPublicDtos.DemandeReponse> listerMesDemandes() {
        return demandeRepository.findByUtilisateurId(SecuriteUtils.utilisateurId()).stream()
                .map(this::mapperDemande)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdministrateurPublicDtos.DemandeReponse> listerDemandes(StatutDemandeAdminPublic statut) {
        List<DemandeAdministrateurPublic> demandes = statut == null
                ? demandeRepository.findAll()
                : demandeRepository.findByStatut(statut);
        return demandes.stream().map(this::mapperDemande).toList();
    }

    @Transactional(readOnly = true)
    public AdministrateurPublicDtos.DemandeReponse consulter(Long id) {
        return mapperDemande(chargerDemande(id));
    }

    @Transactional(readOnly = true)
    public AdministrateurPublicDtos.DemandeDetailReponse consulterMoi(Long id) {
        DemandeAdministrateurPublic demande = chargerDemande(id);
        if (!demande.getUtilisateur().getId().equals(SecuriteUtils.utilisateurId())) {
            throw new AccesRefuseException("Cette demande ne vous appartient pas");
        }
        return construireDetail(demande);
    }

    @Transactional(readOnly = true)
    public AdministrateurPublicDtos.DemandeDetailReponse consulterDetail(Long id) {
        return construireDetail(chargerDemande(id));
    }

    @Transactional
    public AdministrateurPublicDtos.DocumentDemandeReponse ajouterDocument(
            Long demandeId, AdministrateurPublicDtos.DocumentDemandeRequete requete) {
        DemandeAdministrateurPublic demande = chargerDemande(demandeId);
        if (!demande.getUtilisateur().getId().equals(SecuriteUtils.utilisateurId())) {
            throw new AccesRefuseException("Cette demande ne vous appartient pas");
        }
        if (documentDemandeRepository.existsByDemandeIdAndDocumentId(demandeId, requete.documentId())) {
            throw new ConflitException("Ce document est deja joint a la demande");
        }
        DocumentDemandeAdministrateurPublic document = new DocumentDemandeAdministrateurPublic();
        document.setDemande(demande);
        document.setDocument(chargerDocument(requete.documentId()));
        document.setTypeJustificatif(requete.typeJustificatif());
        return mapperDocument(documentDemandeRepository.save(document));
    }

    @Transactional(readOnly = true)
    public List<AdministrateurPublicDtos.DocumentDemandeReponse> listerDocuments(Long demandeId) {
        chargerDemande(demandeId);
        return documentDemandeRepository.findByDemandeId(demandeId).stream()
                .map(this::mapperDocument)
                .toList();
    }

    @Transactional
    public AdministrateurPublicDtos.DemandeReponse verifier(
            Long demandeId, AdministrateurPublicDtos.VerificationRequete requete) {
        DemandeAdministrateurPublic demande = chargerDemande(demandeId);
        Utilisateur verificateur = utilisateurCourant();
        VerificationAdministrateurPublic verification = new VerificationAdministrateurPublic();
        verification.setDemande(demande);
        verification.setVerificateurUtilisateur(verificateur);
        verification.setResultat(requete.resultat());
        verification.setObservations(requete.observations());
        verificationRepository.save(verification);
        if (demande.getStatut() == StatutDemandeAdminPublic.EN_ATTENTE) {
            demande.setStatut(StatutDemandeAdminPublic.EN_EXAMEN);
        }
        demande.setModifiePar(verificateur.getId());
        demande = demandeRepository.save(demande);
        auditService.auditer(verificateur, "VERIFICATION_DEMANDE_PUBLIC_AGENT",
                "demande_administrateur_public", demande.getId());
        return mapperDemande(demande);
    }

    @Transactional
    public AdministrateurPublicDtos.DemandeReponse decider(
            Long demandeId, AdministrateurPublicDtos.DecisionRequete requete) {
        DemandeAdministrateurPublic demande = chargerDemande(demandeId);
        Utilisateur decideur = utilisateurCourant();

        if (!SecuriteUtils.aRole("SUPER_ADMINISTRATEUR")) {
            throw new AccesRefuseException(
                    "Seul un super administrateur peut decider d'une demande agent public");
        }
        if (demande.getUtilisateur().getId().equals(decideur.getId())) {
            throw new AccesRefuseException("Un utilisateur ne peut pas decider de sa propre demande");
        }

        DecisionAdministrateurPublic decision = new DecisionAdministrateurPublic();
        decision.setDemande(demande);
        decision.setDecideurUtilisateur(decideur);
        decision.setDecision(requete.decision());
        decision.setMotif(requete.motif());
        decisionRepository.save(decision);

        switch (requete.decision()) {
            case APPROUVEE -> {
                demande.setStatut(StatutDemandeAdminPublic.APPROUVEE);
                demande.setMotifRejet(null);
                creerOuMettreAJourProfil(demande);
                authService.attribuerRole(demande.getUtilisateur(), CodeRole.PUBLIC_AGENT);
            }
            case REJETEE -> {
                demande.setStatut(StatutDemandeAdminPublic.REJETEE);
                demande.setMotifRejet(requete.motif());
            }
            case INFORMATIONS_COMPLEMENTAIRES_REQUISES ->
                    demande.setStatut(StatutDemandeAdminPublic.INFORMATIONS_COMPLEMENTAIRES_REQUISES);
        }
        demande.setModifiePar(decideur.getId());
        demande = demandeRepository.save(demande);

        String message = switch (requete.decision()) {
            case APPROUVEE -> "Votre demande d'administrateur public a ete approuvee.";
            case REJETEE -> "Votre demande d'administrateur public a ete rejetee."
                    + (requete.motif() == null ? "" : " Motif : " + requete.motif());
            case INFORMATIONS_COMPLEMENTAIRES_REQUISES ->
                    "Des informations complementaires sont requises pour votre demande.";
        };
        notificationService.envoyer(demande.getUtilisateur(), "DEMANDE_PUBLIC_AGENT",
                "Decision sur votre demande", message);
        auditService.auditer(decideur, "DECISION_DEMANDE_PUBLIC_AGENT",
                "demande_administrateur_public", demande.getId());
        return mapperDemande(demande);
    }

    @Transactional(readOnly = true)
    public AdministrateurPublicDtos.ProfilReponse profilCourant() {
        return mapperProfil(profilRepository.findByUtilisateurId(SecuriteUtils.utilisateurId())
                .orElseThrow(() -> new RessourceNotFoundException(
                        "Profil administrateur public de l'utilisateur courant")));
    }

    @Transactional(readOnly = true)
    public List<AdministrateurPublicDtos.ProfilReponse> listerProfils(Long institutionId) {
        List<ProfilAdministrateurPublic> profils = institutionId == null
                ? profilRepository.findAll()
                : profilRepository.findByInstitutionId(institutionId);
        return profils.stream().map(this::mapperProfil).toList();
    }

    @Transactional
    public AdministrateurPublicDtos.ProfilReponse mettreAJourProfil(
            AdministrateurPublicDtos.ProfilRequete requete) {
        ProfilAdministrateurPublic profil = profilRepository.findByUtilisateurId(SecuriteUtils.utilisateurId())
                .orElseThrow(() -> new RessourceNotFoundException(
                        "Profil administrateur public de l'utilisateur courant"));
        profil.setFonction(requete.fonction());
        profil.setServiceDepartement(requete.serviceDepartement());
        profil.setTelephoneProfessionnel(requete.telephoneProfessionnel());
        profil.setEmailProfessionnel(requete.emailProfessionnel());
        profil = profilRepository.save(profil);
        return mapperProfil(profil);
    }

    private void creerOuMettreAJourProfil(DemandeAdministrateurPublic demande) {
        ProfilAdministrateurPublic profil = profilRepository
                .findByUtilisateurId(demande.getUtilisateur().getId())
                .orElseGet(ProfilAdministrateurPublic::new);
        profil.setUtilisateur(demande.getUtilisateur());
        profil.setInstitution(demande.getInstitution());
        profil.setFonction(demande.getFonction());
        profil.setServiceDepartement(demande.getServiceDepartement());
        profil.setTelephoneProfessionnel(demande.getTelephoneProfessionnel());
        profil.setEmailProfessionnel(demande.getEmailProfessionnel());
        profilRepository.save(profil);
    }


    private AdministrateurPublicDtos.DemandeDetailReponse construireDetail(DemandeAdministrateurPublic demande) {
        var docs = documentDemandeRepository.findByDemandeId(demande.getId()).stream().map(this::mapperDocument).toList();
        var verifs = verificationRepository.findByDemandeIdOrderByDateVerificationAsc(demande.getId()).stream()
                .map(v -> new AdministrateurPublicDtos.VerificationReponse(v.getId(), v.getResultat().name(), v.getObservations(), v.getDateVerification(), v.getVerificateurUtilisateur().getId()))
                .toList();
        var decs = decisionRepository.findByDemandeIdOrderByDateDecisionAsc(demande.getId()).stream()
                .map(d -> new AdministrateurPublicDtos.DecisionHistoriqueReponse(d.getId(), d.getDecision().name(), d.getMotif(), d.getDateDecision(), d.getDecideurUtilisateur().getId()))
                .toList();
        return new AdministrateurPublicDtos.DemandeDetailReponse(mapperDemande(demande), docs, verifs, decs);
    }
    private DemandeAdministrateurPublic chargerDemande(Long id) {
        return demandeRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Demande administrateur public", id));
    }

    private InstitutionPublique chargerInstitution(Long id) {
        return institutionRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Institution publique", id));
    }

    private Document chargerDocument(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Document", id));
    }

    private Utilisateur utilisateurCourant() {
        return utilisateurRepository.findById(SecuriteUtils.utilisateurId())
                .orElseThrow(() -> new RessourceNotFoundException("Utilisateur", SecuriteUtils.utilisateurId()));
    }

    private AdministrateurPublicDtos.DemandeReponse mapperDemande(DemandeAdministrateurPublic demande) {
        return new AdministrateurPublicDtos.DemandeReponse(
                demande.getId(),
                demande.getUtilisateur().getId(),
                demande.getUtilisateur().getAdresseEmail(),
                demande.getInstitution().getId(),
                demande.getInstitution().getNomOfficiel(),
                demande.getMinistereRattachement(),
                demande.getCategorieInstitution(),
                demande.getAdresseInstitution(),
                demande.getProvince() == null ? null : demande.getProvince().getId(),
                demande.getCommune() == null ? null : demande.getCommune().getId(),
                demande.getFonction(),
                demande.getServiceDepartement(),
                demande.getTelephoneProfessionnel(),
                demande.getEmailProfessionnel(),
                demande.getResponsabilites(),
                demande.getStatut(),
                demande.getMotifRejet(),
                demande.getDateCreation(),
                demande.getDateModification()
        );
    }

    private AdministrateurPublicDtos.DocumentDemandeReponse mapperDocument(
            DocumentDemandeAdministrateurPublic document) {
        return new AdministrateurPublicDtos.DocumentDemandeReponse(document.getId(),
                document.getDemande().getId(), document.getDocument().getId(),
                document.getTypeJustificatif());
    }

    private AdministrateurPublicDtos.ProfilReponse mapperProfil(ProfilAdministrateurPublic profil) {
        return new AdministrateurPublicDtos.ProfilReponse(
                profil.getId(),
                profil.getUtilisateur().getId(),
                profil.getUtilisateur().getAdresseEmail(),
                profil.getInstitution().getId(),
                profil.getInstitution().getNomOfficiel(),
                profil.getFonction(),
                profil.getServiceDepartement(),
                profil.getTelephoneProfessionnel(),
                profil.getEmailProfessionnel(),
                profil.getStatutProfessionnel(),
                profil.getDateRattachement(),
                profil.getDateCreation(),
                profil.getDateModification()
        );
    }
}


