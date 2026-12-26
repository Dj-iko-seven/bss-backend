package bi.bss.backend.profil.service;

import bi.bss.backend.audit.service.AuditService;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.document.entity.Document;
import bi.bss.backend.document.repository.DocumentRepository;
import bi.bss.backend.enums.DecisionVerification;
import bi.bss.backend.enums.StatutVerificationEntreprise;
import bi.bss.backend.geographie.entity.Localisation;
import bi.bss.backend.geographie.repository.LocalisationRepository;
import bi.bss.backend.notification.service.NotificationService;
import bi.bss.backend.profil.dto.CitoyenDtos;
import bi.bss.backend.profil.entity.DecisionVerificationEntreprise;
import bi.bss.backend.profil.entity.ProfilEntreprise;
import bi.bss.backend.profil.entity.VerificationEntreprise;
import bi.bss.backend.profil.repository.DecisionVerificationEntrepriseRepository;
import bi.bss.backend.profil.repository.ProfilEntrepriseRepository;
import bi.bss.backend.profil.repository.VerificationEntrepriseRepository;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import bi.bss.backend.securite.security.SecuriteUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EntrepriseService {

    private final ProfilEntrepriseRepository profilEntrepriseRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final LocalisationRepository localisationRepository;
    private final bi.bss.backend.geographie.repository.ProvinceRepository provinceRepository;
    private final bi.bss.backend.geographie.repository.CommuneRepository communeRepository;
    private final DocumentRepository documentRepository;
    private final VerificationEntrepriseRepository verificationRepository;
    private final DecisionVerificationEntrepriseRepository decisionRepository;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public EntrepriseService(ProfilEntrepriseRepository profilEntrepriseRepository,
                             UtilisateurRepository utilisateurRepository,
                             LocalisationRepository localisationRepository,
                             bi.bss.backend.geographie.repository.ProvinceRepository provinceRepository,
                             bi.bss.backend.geographie.repository.CommuneRepository communeRepository,
                             DocumentRepository documentRepository,
                             VerificationEntrepriseRepository verificationRepository,
                             DecisionVerificationEntrepriseRepository decisionRepository,
                             NotificationService notificationService,
                             AuditService auditService) {
        this.profilEntrepriseRepository = profilEntrepriseRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.localisationRepository = localisationRepository;
        this.provinceRepository = provinceRepository;
        this.communeRepository = communeRepository;
        this.documentRepository = documentRepository;
        this.verificationRepository = verificationRepository;
        this.decisionRepository = decisionRepository;
        this.notificationService = notificationService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public CitoyenDtos.ProfilEntrepriseReponse profilCourant() {
        return mapper(chargerProfilCourant());
    }

    @Transactional
    public CitoyenDtos.ProfilEntrepriseReponse mettreAJourProfil(CitoyenDtos.ProfilEntrepriseRequete requete) {
        ProfilEntreprise profil = chargerProfilCourant();
        profil.setNomOfficiel(requete.nomOfficiel());
        profil.setNomCommercial(requete.nomCommercial());
        profil.setNumeroEnregistrement(requete.numeroEnregistrement());
        profil.setIdentifiantFiscal(requete.identifiantFiscal());
        profil.setSecteurActivite(requete.secteurActivite());
        profil.setDescriptionActivite(requete.descriptionActivite());
        profil.setTelephoneEntreprise(requete.telephoneEntreprise());
        profil.setEmailEntreprise(requete.emailEntreprise());
        profil.setAdresse(requete.adresse());
        profil.setLocalisation(chargerLocalisation(requete.localisationId()));
        profil.setProvince(requete.provinceId() == null ? null : provinceRepository.findById(requete.provinceId()).orElseThrow(() -> new RessourceNotFoundException("Province", requete.provinceId())));
        profil.setCommune(requete.communeId() == null ? null : communeRepository.findById(requete.communeId()).orElseThrow(() -> new RessourceNotFoundException("Commune", requete.communeId())));
        profil.setInformationsComplementaires(requete.informationsComplementaires());
        profil.setDocumentLogo(chargerDocument(requete.documentLogoId()));
        profil = profilEntrepriseRepository.save(profil);
        auditService.auditer(profil.getUtilisateur(), "MISE_A_JOUR_PROFIL_ENTREPRISE", "profil_entreprise",
                profil.getId());
        return mapper(profil);
    }

    @Transactional(readOnly = true)
    public List<CitoyenDtos.ProfilEntrepriseReponse> lister(StatutVerificationEntreprise statut) {
        List<ProfilEntreprise> profils = statut == null
                ? profilEntrepriseRepository.findAll()
                : profilEntrepriseRepository.findByStatutVerification(statut);
        return profils.stream()
                .filter(profil -> !Boolean.TRUE.equals(profil.getEstSupprime()))
                .map(this::mapper)
                .toList();
    }

    @Transactional(readOnly = true)
    public CitoyenDtos.ProfilEntrepriseReponse consulter(Long id) {
        return mapper(chargerProfil(id));
    }

    @Transactional
    public CitoyenDtos.ProfilEntrepriseReponse verifier(Long id,
                                                        CitoyenDtos.VerificationEntrepriseRequete requete) {
        ProfilEntreprise profil = chargerProfil(id);
        Utilisateur verificateur = utilisateurCourant();
        VerificationEntreprise verification = new VerificationEntreprise();
        verification.setProfilEntreprise(profil);
        verification.setVerificateurUtilisateur(verificateur);
        verification.setResultat(requete.resultat());
        verification.setObservations(requete.observations());
        verificationRepository.save(verification);
        profil.setStatutVerification(StatutVerificationEntreprise.EN_EXAMEN);
        profil = profilEntrepriseRepository.save(profil);
        auditService.auditer(verificateur, "VERIFICATION_ENTREPRISE", "profil_entreprise", profil.getId());
        return mapper(profil);
    }

    @Transactional
    public CitoyenDtos.ProfilEntrepriseReponse decider(Long id,
                                                       CitoyenDtos.DecisionEntrepriseRequete requete) {
        ProfilEntreprise profil = chargerProfil(id);
        Utilisateur decideur = utilisateurCourant();
        DecisionVerificationEntreprise decision = new DecisionVerificationEntreprise();
        decision.setProfilEntreprise(profil);
        decision.setDecideurUtilisateur(decideur);
        decision.setDecision(requete.decision());
        decision.setMotif(requete.motif());
        decisionRepository.save(decision);

        StatutVerificationEntreprise statut = switch (requete.decision()) {
            case APPROUVEE -> StatutVerificationEntreprise.VERIFIEE;
            case REJETEE -> StatutVerificationEntreprise.REJETEE;
            case SUSPENDUE -> StatutVerificationEntreprise.SUSPENDUE;
        };
        profil.setStatutVerification(statut);
        profil = profilEntrepriseRepository.save(profil);
        notificationService.envoyer(profil.getUtilisateur(), "ENTREPRISE",
                "Verification de votre entreprise",
                "Le statut de verification de votre entreprise est desormais : " + statut
                        + (requete.motif() == null || requete.motif().isBlank() ? ""
                        : " (motif : " + requete.motif() + ")"));
        auditService.auditer(decideur, "DECISION_ENTREPRISE", "profil_entreprise", profil.getId());
        return mapper(profil);
    }

    private ProfilEntreprise chargerProfilCourant() {
        return profilEntrepriseRepository.findByUtilisateurId(SecuriteUtils.utilisateurId())
                .orElseThrow(() -> new RessourceNotFoundException("Profil entreprise de l'utilisateur courant"));
    }

    private ProfilEntreprise chargerProfil(Long id) {
        return profilEntrepriseRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Profil entreprise", id));
    }

    private Utilisateur utilisateurCourant() {
        return utilisateurRepository.findById(SecuriteUtils.utilisateurId())
                .orElseThrow(() -> new RessourceNotFoundException("Utilisateur", SecuriteUtils.utilisateurId()));
    }

    private Localisation chargerLocalisation(Long id) {
        return id == null ? null : localisationRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Localisation", id));
    }

    private Document chargerDocument(Long id) {
        return id == null ? null : documentRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Document", id));
    }

    private CitoyenDtos.ProfilEntrepriseReponse mapper(ProfilEntreprise profil) {
        return new CitoyenDtos.ProfilEntrepriseReponse(
                profil.getId(),
                profil.getUtilisateur().getId(),
                profil.getUtilisateur().getAdresseEmail(),
                profil.getNomOfficiel(),
                profil.getNomCommercial(),
                profil.getNumeroEnregistrement(),
                profil.getIdentifiantFiscal(),
                profil.getSecteurActivite(),
                profil.getDescriptionActivite(),
                profil.getTelephoneEntreprise(),
                profil.getEmailEntreprise(),
                profil.getAdresse(),
                profil.getLocalisation() == null ? null : profil.getLocalisation().getId(),
                profil.getProvince() == null ? null : profil.getProvince().getId(),
                profil.getCommune() == null ? null : profil.getCommune().getId(),
                profil.getInformationsComplementaires(),
                profil.getStatutVerification(),
                profil.getDocumentLogo() == null ? null : profil.getDocumentLogo().getId(),
                profil.getDateCreation(),
                profil.getDateModification()
        );
    }
}




