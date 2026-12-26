package bi.bss.backend.securite.service;

import bi.bss.backend.administrateur.entity.DemandeAdministrateurPublic;
import bi.bss.backend.administrateur.repository.DemandeAdministrateurPublicRepository;
import bi.bss.backend.administrateur.repository.DocumentDemandeAdministrateurPublicRepository;
import bi.bss.backend.audit.service.AuditService;
import bi.bss.backend.common.exception.AccesRefuseException;
import bi.bss.backend.common.exception.ConflitException;
import bi.bss.backend.common.exception.RegleMetierException;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.common.util.HachageUtils;
import bi.bss.backend.common.util.RequeteUtils;
import bi.bss.backend.document.repository.DocumentRepository;
import bi.bss.backend.entreprise.repository.DocumentEntrepriseRepository;
import bi.bss.backend.enums.CodeRole;
import bi.bss.backend.enums.NiveauGravite;
import bi.bss.backend.enums.ResultatOperation;
import bi.bss.backend.enums.StatutCompte;
import bi.bss.backend.enums.StatutDemandeAdminPublic;
import bi.bss.backend.enums.TypeInscription;
import bi.bss.backend.geographie.entity.Colline;
import bi.bss.backend.geographie.entity.Commune;
import bi.bss.backend.geographie.entity.Province;
import bi.bss.backend.geographie.entity.Zone;
import bi.bss.backend.geographie.repository.CollineRepository;
import bi.bss.backend.geographie.repository.CommuneRepository;
import bi.bss.backend.geographie.repository.ProvinceRepository;
import bi.bss.backend.geographie.repository.ZoneRepository;
import bi.bss.backend.institution.entity.InstitutionPublique;
import bi.bss.backend.institution.repository.InstitutionPubliqueRepository;
import bi.bss.backend.langue.entity.Langue;
import bi.bss.backend.langue.entity.PreferenceLangueUtilisateur;
import bi.bss.backend.langue.repository.LangueRepository;
import bi.bss.backend.langue.repository.PreferenceLangueUtilisateurRepository;
import bi.bss.backend.notification.service.NotificationService;
import bi.bss.backend.profil.entity.ProfilCitoyen;
import bi.bss.backend.profil.entity.ProfilEntreprise;
import bi.bss.backend.profil.repository.ProfilCitoyenRepository;
import bi.bss.backend.profil.repository.ProfilEntrepriseRepository;
import bi.bss.backend.securite.dto.AuthDtos;
import bi.bss.backend.securite.entity.JetonReinitialisationMotDePasse;
import bi.bss.backend.securite.entity.Role;
import bi.bss.backend.securite.entity.SessionUtilisateur;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.entity.UtilisateurRole;
import bi.bss.backend.securite.entity.VerificationAdresseEmail;
import bi.bss.backend.securite.entity.VerificationTelephone;
import bi.bss.backend.securite.repository.JetonReinitialisationMotDePasseRepository;
import bi.bss.backend.securite.repository.RoleRepository;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import bi.bss.backend.securite.repository.UtilisateurRoleRepository;
import bi.bss.backend.securite.repository.VerificationAdresseEmailRepository;
import bi.bss.backend.securite.repository.VerificationTelephoneRepository;
import bi.bss.backend.securite.security.JwtService;
import bi.bss.backend.securite.security.SecuriteUtils;
import bi.bss.backend.securite.security.UtilisateurDetailsService;
import bi.bss.backend.securite.security.UtilisateurPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final SecureRandom ALEATOIRE = new SecureRandom();

    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final UtilisateurRoleRepository utilisateurRoleRepository;
    private final ProfilCitoyenRepository profilCitoyenRepository;
    private final ProfilEntrepriseRepository profilEntrepriseRepository;
    private final DocumentEntrepriseRepository documentEntrepriseRepository;
    private final DemandeAdministrateurPublicRepository demandeAdministrateurRepository;
    private final DocumentDemandeAdministrateurPublicRepository documentDemandeAdministrateurPublicRepository;
    private final InstitutionPubliqueRepository institutionRepository;
    private final ProvinceRepository provinceRepository;
    private final CommuneRepository communeRepository;
    private final ZoneRepository zoneRepository;
    private final CollineRepository collineRepository;
    private final LangueRepository langueRepository;
    private final PreferenceLangueUtilisateurRepository preferenceLangueRepository;
    private final VerificationAdresseEmailRepository verificationEmailRepository;
    private final VerificationTelephoneRepository verificationTelephoneRepository;
    private final JetonReinitialisationMotDePasseRepository jetonRepository;
    private final DocumentRepository documentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SessionService sessionService;
    private final UtilisateurDetailsService utilisateurDetailsService;
    private final UtilisateurMapper utilisateurMapper;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public AuthService(UtilisateurRepository utilisateurRepository,
                       RoleRepository roleRepository,
                       UtilisateurRoleRepository utilisateurRoleRepository,
                       ProfilCitoyenRepository profilCitoyenRepository,
                       ProfilEntrepriseRepository profilEntrepriseRepository,
                       DocumentEntrepriseRepository documentEntrepriseRepository,
                       DemandeAdministrateurPublicRepository demandeAdministrateurRepository,
                       DocumentDemandeAdministrateurPublicRepository documentDemandeAdministrateurPublicRepository,
                       InstitutionPubliqueRepository institutionRepository,
                       ProvinceRepository provinceRepository,
                       CommuneRepository communeRepository,
                       ZoneRepository zoneRepository,
                       CollineRepository collineRepository,
                       LangueRepository langueRepository,
                       PreferenceLangueUtilisateurRepository preferenceLangueRepository,
                       VerificationAdresseEmailRepository verificationEmailRepository,
                       VerificationTelephoneRepository verificationTelephoneRepository,
                       JetonReinitialisationMotDePasseRepository jetonRepository,
                       DocumentRepository documentRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       SessionService sessionService,
                       UtilisateurDetailsService utilisateurDetailsService,
                       UtilisateurMapper utilisateurMapper,
                       NotificationService notificationService,
                       AuditService auditService) {
        this.utilisateurRepository = utilisateurRepository;
        this.roleRepository = roleRepository;
        this.utilisateurRoleRepository = utilisateurRoleRepository;
        this.profilCitoyenRepository = profilCitoyenRepository;
        this.profilEntrepriseRepository = profilEntrepriseRepository;
        this.documentEntrepriseRepository = documentEntrepriseRepository;
        this.demandeAdministrateurRepository = demandeAdministrateurRepository;
        this.documentDemandeAdministrateurPublicRepository = documentDemandeAdministrateurPublicRepository;
        this.institutionRepository = institutionRepository;
        this.provinceRepository = provinceRepository;
        this.communeRepository = communeRepository;
        this.zoneRepository = zoneRepository;
        this.collineRepository = collineRepository;
        this.langueRepository = langueRepository;
        this.preferenceLangueRepository = preferenceLangueRepository;
        this.verificationEmailRepository = verificationEmailRepository;
        this.verificationTelephoneRepository = verificationTelephoneRepository;
        this.jetonRepository = jetonRepository;
        this.documentRepository = documentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.sessionService = sessionService;
        this.utilisateurDetailsService = utilisateurDetailsService;
        this.utilisateurMapper = utilisateurMapper;
        this.notificationService = notificationService;
        this.auditService = auditService;
    }

    @Transactional
    public AuthDtos.UtilisateurReponse inscrireCitoyen(AuthDtos.InscriptionCitoyenRequete requete) {
        verifierEmailDisponible(requete.email());
        Utilisateur utilisateur = creerUtilisateur(requete.email(), requete.motDePasse(), requete.telephone());
        attribuerRole(utilisateur, CodeRole.CITOYEN);

        ProfilCitoyen profil = new ProfilCitoyen();
        profil.setUtilisateur(utilisateur);
        profil.setPrenom(requete.prenom());
        profil.setNom(requete.nom());
        profil.setTelephone(requete.telephone());
        profil.setDateNaissance(requete.dateNaissance());
        profil.setProvince(chargerProvince(requete.provinceId()));
        profil.setCommune(chargerCommune(requete.communeId()));
        profil.setZone(chargerZone(requete.zoneId()));
        profil.setColline(chargerColline(requete.collineId()));
        profilCitoyenRepository.save(profil);

        definirLangue(utilisateur, requete.codeLangue());
        notificationService.envoyer(utilisateur, "COMPTE",
                "Bienvenue sur Burundi Smart Service",
                "Votre compte citoyen a ete cree avec succes.");
        return utilisateurMapper.versReponse(utilisateur);
    }

    @Transactional
    public AuthDtos.UtilisateurReponse inscrireEntreprise(AuthDtos.InscriptionEntrepriseRequete requete) {
        verifierEmailDisponible(requete.email());
        Utilisateur utilisateur = creerUtilisateur(requete.email(), requete.motDePasse(), requete.telephone());
        attribuerRole(utilisateur, CodeRole.ENTREPRISE);

        ProfilEntreprise profil = new ProfilEntreprise();
        profil.setUtilisateur(utilisateur);
        profil.setNomOfficiel(requete.nomOfficiel());
        profil.setNomCommercial(requete.nomCommercial());
        profil.setNumeroEnregistrement(requete.numeroEnregistrement());
        profil.setIdentifiantFiscal(requete.identifiantFiscal());
        profil.setSecteurActivite(requete.secteurActivite());
        profil.setTelephoneEntreprise(requete.telephone());
        profil.setEmailEntreprise(requete.email());
        profil.setAdresse(requete.adresse());
        profil.setProvince(requete.provinceId() == null ? null : provinceRepository.findById(requete.provinceId())
                .orElseThrow(() -> new RessourceNotFoundException("Province", requete.provinceId())));
        profil.setCommune(requete.communeId() == null ? null : communeRepository.findById(requete.communeId())
                .orElseThrow(() -> new RessourceNotFoundException("Commune", requete.communeId())));
        if (requete.documentLogoId() != null) {
            profil.setDocumentLogo(documentRepository.findById(requete.documentLogoId())
                    .orElseThrow(() -> new RessourceNotFoundException("Document", requete.documentLogoId())));
        }
        profil.setInformationsComplementaires(requete.informationsComplementaires());
        profil = profilEntrepriseRepository.save(profil);
        if (requete.documentsJustificatifs() != null) {
            for (AuthDtos.DocumentInscriptionRequete docReq : requete.documentsJustificatifs()) {
                if (docReq == null || docReq.documentId() == null) continue;
                if (documentEntrepriseRepository.existsByProfilEntrepriseIdAndDocumentId(profil.getId(), docReq.documentId())) continue;
                bi.bss.backend.entreprise.entity.DocumentEntreprise de = new bi.bss.backend.entreprise.entity.DocumentEntreprise();
                de.setProfilEntreprise(profil);
                de.setDocument(documentRepository.findById(docReq.documentId())
                        .orElseThrow(() -> new RessourceNotFoundException("Document", docReq.documentId())));
                de.setTypeJustificatif(docReq.typeJustificatif());
                documentEntrepriseRepository.save(de);
            }
        }

        definirLangue(utilisateur, requete.codeLangue());
        notificationService.envoyer(utilisateur, "COMPTE",
                "Bienvenue sur Burundi Smart Service",
                "Votre compte entreprise a ete cree. Il sera verifie par un administrateur.");
        return utilisateurMapper.versReponse(utilisateur);
    }

    @Transactional(readOnly = true)
    public List<AuthDtos.OptionInscription> optionsInscription() {
        return List.of(
                new AuthDtos.OptionInscription(TypeInscription.CITOYEN, "Citoyen"),
                new AuthDtos.OptionInscription(TypeInscription.ENTREPRISE, "Entreprise"),
                new AuthDtos.OptionInscription(TypeInscription.PUBLIC_AGENT, "Agent public")
        );
    }

    @Transactional
    public AuthDtos.InscriptionReponse inscrire(AuthDtos.InscriptionUnifieeRequete requete) {
        return switch (requete.typeCompte()) {
            case CITOYEN -> {
                if (requete.citoyen() == null) {
                    throw new RegleMetierException("Le formulaire citoyen est requis");
                }
                yield new AuthDtos.InscriptionReponse(inscrireCitoyen(requete.citoyen()), null, null);
            }
            case ENTREPRISE -> {
                if (requete.entreprise() == null) {
                    throw new RegleMetierException("Le formulaire entreprise est requis");
                }
                yield new AuthDtos.InscriptionReponse(inscrireEntreprise(requete.entreprise()), null, null);
            }
            case PUBLIC_AGENT -> {
                if (requete.agentPublic() == null) {
                    throw new RegleMetierException("Le formulaire agent public est requis");
                }
                yield inscrireAgentPublic(requete.agentPublic());
            }
        };
    }

    @Transactional
    public AuthDtos.InscriptionReponse inscrireAgentPublic(AuthDtos.InscriptionAgentPublicRequete requete) {
        verifierEmailDisponible(requete.email());
        Utilisateur utilisateur = creerUtilisateur(requete.email(), requete.motDePasse(), requete.telephone());

        ProfilCitoyen identite = new ProfilCitoyen();
        identite.setUtilisateur(utilisateur);
        identite.setPrenom(requete.prenom());
        identite.setNom(requete.nom());
        identite.setTelephone(requete.telephone());
        profilCitoyenRepository.save(identite);

        definirLangue(utilisateur, requete.codeLangue());

        InstitutionPublique institution = institutionRepository.findById(requete.institutionId())
                .orElseThrow(() -> new RessourceNotFoundException(
                        "Institution publique", requete.institutionId()));

        DemandeAdministrateurPublic demande = new DemandeAdministrateurPublic();
        demande.setUtilisateur(utilisateur);
        demande.setInstitution(institution);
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
        demande = demandeAdministrateurRepository.save(demande);
        if (requete.documentsJustificatifs() != null) {
            for (AuthDtos.DocumentInscriptionRequete docReq : requete.documentsJustificatifs()) {
                if (docReq == null || docReq.documentId() == null) continue;
                bi.bss.backend.administrateur.entity.DocumentDemandeAdministrateurPublic doc = new bi.bss.backend.administrateur.entity.DocumentDemandeAdministrateurPublic();
                doc.setDemande(demande);
                doc.setDocument(documentRepository.findById(docReq.documentId())
                        .orElseThrow(() -> new RessourceNotFoundException("Document", docReq.documentId())));
                doc.setTypeJustificatif(docReq.typeJustificatif());
                documentDemandeAdministrateurPublicRepository.save(doc);
            }
        }

        auditService.auditer(utilisateur, "SOUMISSION_DEMANDE_PUBLIC_AGENT",
                "demande_administrateur_public", demande.getId());
        notificationService.envoyer(utilisateur, "DEMANDE_PUBLIC_AGENT",
                "Demande agent public recue",
                "Votre demande est en attente de validation par un super administrateur.");
        return new AuthDtos.InscriptionReponse(utilisateurMapper.versReponse(utilisateur),
                demande.getId(), demande.getStatut().name());
    }

    @Transactional
    public AuthDtos.JetonReponse connecter(AuthDtos.ConnexionRequete requete, HttpServletRequest httpRequete) {
        String ip = RequeteUtils.adresseIp(httpRequete);
        String appareil = RequeteUtils.appareil(httpRequete);
        Utilisateur utilisateur = utilisateurRepository.findByAdresseEmail(requete.email()).orElse(null);
        if (utilisateur == null || Boolean.TRUE.equals(utilisateur.getEstSupprime())) {
            auditService.securite(null, "CONNEXION_ECHEC", NiveauGravite.MOYEN, ip, appareil,
                    "Tentative de connexion avec un email inconnu: " + requete.email());
            throw new BadCredentialsException("Email ou mot de passe incorrect");
        }
        if (!passwordEncoder.matches(requete.motDePasse(), utilisateur.getMotDePasse())) {
            auditService.securite(utilisateur, "CONNEXION_ECHEC", NiveauGravite.MOYEN, ip, appareil,
                    "Mot de passe incorrect");
            throw new BadCredentialsException("Email ou mot de passe incorrect");
        }
        if (utilisateur.getStatutCompte() != StatutCompte.ACTIF) {
            auditService.securite(utilisateur, "COMPTE_NON_ACTIF", NiveauGravite.ELEVE, ip, appareil,
                    "Statut du compte: " + utilisateur.getStatutCompte());
            throw new AccesRefuseException("Votre compte n'est pas actif (" + utilisateur.getStatutCompte() + ")");
        }

        UtilisateurPrincipal principal = (UtilisateurPrincipal)
                utilisateurDetailsService.loadUserByUsername(utilisateur.getAdresseEmail());
        Set<String> roles = principal.getRoles();
        List<String> permissions = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(autorite -> !autorite.startsWith("ROLE_"))
                .toList();
        JwtService.JetonGenere jeton = jwtService.generer(utilisateur, roles, permissions);
        sessionService.ouvrir(utilisateur, jeton, ip, appareil);
        auditService.journaliser(utilisateur, premierRole(roles), "CONNEXION", "utilisateur",
                utilisateur.getId(), ip, appareil, ResultatOperation.SUCCES);
        return new AuthDtos.JetonReponse(jeton.jeton(), "Bearer",
                jwtService.getDureeMinutes() * 60, utilisateurMapper.versReponse(utilisateur));
    }

    @Transactional
    public void deconnecter(HttpServletRequest httpRequete) {
        String enTete = httpRequete.getHeader("Authorization");
        Long utilisateurId = null;
        try {
            utilisateurId = SecuriteUtils.utilisateurId();
        } catch (RuntimeException ignore) {
            // deconnexion tolerante si le contexte n'est pas disponible
        }
        if (enTete != null && enTete.startsWith("Bearer ")) {
            try {
                String jeton = enTete.substring(7).trim();
                String jti = jwtService.extraireJti(jeton);
                sessionService.revoquerParJtiHash(HachageUtils.sha256Hex(jti));
            } catch (RuntimeException ignore) {
                // jeton deja expire ou invalide : rien a revoquer
            }
        }
        if (utilisateurId != null) {
            Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId).orElse(null);
            auditService.journaliser(utilisateur, null, "DECONNEXION", "utilisateur", utilisateurId,
                    RequeteUtils.adresseIp(httpRequete), RequeteUtils.appareil(httpRequete),
                    ResultatOperation.SUCCES);
        }
    }

    @Transactional(readOnly = true)
    public AuthDtos.UtilisateurReponse profilCourant() {
        return utilisateurMapper.versReponse(utilisateurCourant());
    }

    @Transactional
    public AuthDtos.UtilisateurReponse mettreAJourProfil(AuthDtos.MiseAJourProfilRequete requete) {
        Utilisateur utilisateur = utilisateurCourant();
        if (requete.telephone() != null) {
            utilisateur.setTelephone(requete.telephone());
        }
        if (requete.codeLangue() != null && !requete.codeLangue().isBlank()) {
            definirLangue(utilisateur, requete.codeLangue());
        }
        utilisateurRepository.save(utilisateur);
        auditService.auditer(utilisateur, "MISE_A_JOUR_PROFIL", "utilisateur", utilisateur.getId());
        return utilisateurMapper.versReponse(utilisateur);
    }

    @Transactional
    public void changerMotDePasse(AuthDtos.ChangementMotDePasseRequete requete) {
        Utilisateur utilisateur = utilisateurCourant();
        if (!passwordEncoder.matches(requete.ancienMotDePasse(), utilisateur.getMotDePasse())) {
            throw new RegleMetierException("Ancien mot de passe incorrect");
        }
        utilisateur.setMotDePasse(passwordEncoder.encode(requete.nouveauMotDePasse()));
        utilisateurRepository.save(utilisateur);
        sessionService.revoquerToutes(utilisateur.getId());
        auditService.securite(utilisateur, "CHANGEMENT_MOT_DE_PASSE", NiveauGravite.MOYEN, null, null,
                "Mot de passe modifie par l'utilisateur");
    }

    @Transactional
    public void demanderReinitialisationMotDePasse(AuthDtos.MotDePasseOublieRequete requete) {
        utilisateurRepository.findByAdresseEmail(requete.email()).ifPresent(utilisateur -> {
            String jetonBrut = UUID.randomUUID().toString().replace("-", "")
                    + UUID.randomUUID().toString().replace("-", "");
            JetonReinitialisationMotDePasse jeton = new JetonReinitialisationMotDePasse();
            jeton.setUtilisateur(utilisateur);
            jeton.setJetonHash(HachageUtils.sha256Hex(jetonBrut));
            jeton.setDateExpiration(Instant.now().plus(30, ChronoUnit.MINUTES));
            jeton.setEstUtilise(false);
            jetonRepository.save(jeton);
            log.info("Jeton de reinitialisation genere pour {} : {}", utilisateur.getAdresseEmail(), jetonBrut);
        });
    }

    @Transactional
    public void reinitialiserMotDePasse(AuthDtos.ReinitialisationMotDePasseRequete requete) {
        JetonReinitialisationMotDePasse jeton = jetonRepository
                .findByJetonHash(HachageUtils.sha256Hex(requete.jeton()))
                .orElseThrow(() -> new RegleMetierException("Jeton de reinitialisation invalide"));
        if (Boolean.TRUE.equals(jeton.getEstUtilise())) {
            throw new RegleMetierException("Ce jeton a deja ete utilise");
        }
        if (jeton.getDateExpiration().isBefore(Instant.now())) {
            throw new RegleMetierException("Ce jeton a expire");
        }
        Utilisateur utilisateur = jeton.getUtilisateur();
        utilisateur.setMotDePasse(passwordEncoder.encode(requete.nouveauMotDePasse()));
        utilisateurRepository.save(utilisateur);
        jeton.setEstUtilise(true);
        jetonRepository.save(jeton);
        sessionService.revoquerToutes(utilisateur.getId());
    }

    @Transactional
    public void demanderVerificationEmail() {
        Utilisateur utilisateur = utilisateurCourant();
        String code = String.format("%06d", ALEATOIRE.nextInt(1_000_000));
        VerificationAdresseEmail verification = new VerificationAdresseEmail();
        verification.setUtilisateur(utilisateur);
        verification.setCodeHash(HachageUtils.sha256Hex(code));
        verification.setDateExpiration(Instant.now().plus(15, ChronoUnit.MINUTES));
        verification.setEstVerifie(false);
        verificationEmailRepository.save(verification);
        log.info("Code de verification email pour {} : {}", utilisateur.getAdresseEmail(), code);
    }

    @Transactional
    public void confirmerVerificationEmail(AuthDtos.VerifierCodeRequete requete) {
        Utilisateur utilisateur = utilisateurCourant();
        VerificationAdresseEmail verification = verificationEmailRepository
                .findFirstByUtilisateurIdOrderByDateCreationDesc(utilisateur.getId())
                .orElseThrow(() -> new RegleMetierException("Aucune verification en cours"));
        verifierCode(verification.getCodeHash(), verification.getDateExpiration(), requete.code());
        verification.setEstVerifie(true);
        verificationEmailRepository.save(verification);
    }

    @Transactional
    public void demanderVerificationTelephone() {
        Utilisateur utilisateur = utilisateurCourant();
        if (utilisateur.getTelephone() == null || utilisateur.getTelephone().isBlank()) {
            throw new RegleMetierException("Aucun numero de telephone renseigne");
        }
        String code = String.format("%06d", ALEATOIRE.nextInt(1_000_000));
        VerificationTelephone verification = new VerificationTelephone();
        verification.setUtilisateur(utilisateur);
        verification.setCodeHash(HachageUtils.sha256Hex(code));
        verification.setDateExpiration(Instant.now().plus(15, ChronoUnit.MINUTES));
        verification.setEstVerifie(false);
        verificationTelephoneRepository.save(verification);
        log.info("Code de verification telephone pour {} : {}", utilisateur.getTelephone(), code);
    }

    @Transactional
    public void confirmerVerificationTelephone(AuthDtos.VerifierCodeRequete requete) {
        Utilisateur utilisateur = utilisateurCourant();
        VerificationTelephone verification = verificationTelephoneRepository
                .findFirstByUtilisateurIdOrderByDateCreationDesc(utilisateur.getId())
                .orElseThrow(() -> new RegleMetierException("Aucune verification en cours"));
        verifierCode(verification.getCodeHash(), verification.getDateExpiration(), requete.code());
        verification.setEstVerifie(true);
        verificationTelephoneRepository.save(verification);
    }

    @Transactional(readOnly = true)
    public List<AuthDtos.SessionReponse> listerSessions() {
        Long utilisateurId = SecuriteUtils.utilisateurId();
        return sessionService.lister(utilisateurId).stream()
                .map(session -> new AuthDtos.SessionReponse(session.getId(), session.getAdresseIp(),
                        session.getAppareil(), session.getDateCreation(), session.getDateExpiration()))
                .toList();
    }

    @Transactional
    public void revoquerSession(Long sessionId) {
        sessionService.revoquer(sessionId, SecuriteUtils.utilisateurId());
    }

    private void verifierCode(String hashAttendu, Instant expiration, String code) {
        if (expiration.isBefore(Instant.now())) {
            throw new RegleMetierException("Le code de verification a expire");
        }
        if (!hashAttendu.equals(HachageUtils.sha256Hex(code))) {
            throw new RegleMetierException("Code de verification incorrect");
        }
    }

    private Utilisateur creerUtilisateur(String email, String motDePasse, String telephone) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setAdresseEmail(email.toLowerCase().trim());
        utilisateur.setMotDePasse(passwordEncoder.encode(motDePasse));
        utilisateur.setTelephone(telephone);
        utilisateur.setStatutCompte(StatutCompte.ACTIF);
        utilisateur.setEstSupprime(false);
        return utilisateurRepository.save(utilisateur);
    }

    private void verifierEmailDisponible(String email) {
        if (utilisateurRepository.existsByAdresseEmail(email.toLowerCase().trim())) {
            throw new ConflitException("Un compte existe deja avec cet email");
        }
    }

    public void attribuerRole(Utilisateur utilisateur, CodeRole codeRole) {
        Role role = roleRepository.findByCode(codeRole)
                .orElseThrow(() -> new RegleMetierException("Role introuvable: " + codeRole));
        if (!utilisateurRoleRepository.existsByUtilisateurIdAndRoleCode(utilisateur.getId(), codeRole)) {
            UtilisateurRole attribution = new UtilisateurRole();
            attribution.setUtilisateur(utilisateur);
            attribution.setRole(role);
            utilisateurRoleRepository.save(attribution);
        }
    }

    private void definirLangue(Utilisateur utilisateur, String codeLangue) {
        Langue langue = resoudreLangue(codeLangue);
        if (langue == null) {
            return;
        }
        PreferenceLangueUtilisateur preference = preferenceLangueRepository
                .findByUtilisateurId(utilisateur.getId())
                .orElseGet(PreferenceLangueUtilisateur::new);
        preference.setUtilisateur(utilisateur);
        preference.setLangue(langue);
        preferenceLangueRepository.save(preference);
    }

    private Langue resoudreLangue(String codeLangue) {
        if (codeLangue == null || codeLangue.isBlank()) {
            return langueRepository.findByEstDefautTrue().orElse(null);
        }
        return langueRepository.findByCode(codeLangue.toUpperCase())
                .orElseThrow(() -> new RegleMetierException("Langue inconnue: " + codeLangue));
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

    private CodeRole premierRole(Set<String> roles) {
        return roles.stream().findFirst().map(code -> {
            try {
                return CodeRole.valueOf(code);
            } catch (IllegalArgumentException ex) {
                return null;
            }
        }).orElse(null);
    }
}








