package bi.bss.backend;

import bi.bss.backend.enums.CodeRole;
import bi.bss.backend.enums.StatutCompte;
import bi.bss.backend.securite.entity.Role;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.entity.UtilisateurRole;
import bi.bss.backend.securite.repository.RoleRepository;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import bi.bss.backend.securite.repository.UtilisateurRoleRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ModulesIntegrationTests extends AbstractIntegrationTest {

    private static final String MOT_DE_PASSE = "MotDePasse123!";

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UtilisateurRoleRepository utilisateurRoleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String base;
    private String suffix;
    private String adminToken;
    private String citoyenToken;
    private String citoyenEmail;
    private String candidatToken;
    private String candidatEmail;
    private String entrepriseToken;
    private String entrepriseEmail;
    private long provinceId;
    private long communeId;
    private long zoneId;
    private long collineId;
    private long institutionId;
    private long typeDocumentId;

    @BeforeAll
    void initialiserLesDonnees() {
        base = "http://127.0.0.1:" + port;
        suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);

        String emailAdmin = "smoke.admin." + suffix + "@bss.test";
        creerUtilisateurAvecRole(emailAdmin, CodeRole.SUPER_ADMIN);
        adminToken = seConnecter(emailAdmin);

        Rep<Map<String, Object>> province = poster("/api/geographie/provinces", adminToken,
                corps("code", "P" + suffix, "nom", "Province Smoke " + suffix));
        assertEquals(201, province.statut(), message(province));
        provinceId = nombre(province.corps(), "id");

        Rep<Map<String, Object>> commune = poster("/api/geographie/communes", adminToken,
                corps("provinceId", provinceId, "code", "C" + suffix, "nom", "Commune Smoke " + suffix));
        assertEquals(201, commune.statut(), message(commune));
        communeId = nombre(commune.corps(), "id");

        Rep<Map<String, Object>> zone = poster("/api/geographie/zones", adminToken,
                corps("communeId", communeId, "code", "Z" + suffix, "nom", "Zone Smoke " + suffix));
        assertEquals(201, zone.statut(), message(zone));
        zoneId = nombre(zone.corps(), "id");

        Rep<Map<String, Object>> colline = poster("/api/geographie/collines", adminToken,
                corps("zoneId", zoneId, "code", "K" + suffix, "nom", "Colline Smoke " + suffix));
        assertEquals(201, colline.statut(), message(colline));
        collineId = nombre(colline.corps(), "id");

        Rep<Map<String, Object>> institution = poster("/api/institutions", adminToken,
                corps("nomOfficiel", "Institution Smoke " + suffix, "typeInstitution", "MINISTERE",
                        "statut", "ACTIF", "provinceId", provinceId, "communeId", communeId));
        assertEquals(201, institution.statut(), message(institution));
        institutionId = nombre(institution.corps(), "id");

        Rep<Map<String, Object>> typeDocument = poster("/api/types-documents", adminToken,
                corps("code", "D" + suffix, "libelle", "Document smoke " + suffix));
        assertEquals(201, typeDocument.statut(), message(typeDocument));
        typeDocumentId = nombre(typeDocument.corps(), "id");

        citoyenEmail = "smoke.citoyen." + suffix + "@bss.test";
        Rep<Map<String, Object>> citoyen = poster("/api/auth/inscription/citoyen", null,
                corps("email", citoyenEmail, "motDePasse", MOT_DE_PASSE, "prenom", "Jean",
                        "nom", "Smoke", "telephone", "+25779000001", "provinceId", provinceId,
                        "communeId", communeId, "zoneId", zoneId, "collineId", collineId, "codeLangue", "FR"));
        assertEquals(201, citoyen.statut(), message(citoyen));
        citoyenToken = seConnecter(citoyenEmail);

        candidatEmail = "smoke.candidat." + suffix + "@bss.test";
        Rep<Map<String, Object>> candidat = poster("/api/auth/inscription/citoyen", null,
                corps("email", candidatEmail, "motDePasse", MOT_DE_PASSE, "prenom", "Alice",
                        "nom", "Candidat", "telephone", "+25779000002", "codeLangue", "FR"));
        assertEquals(201, candidat.statut(), message(candidat));
        candidatToken = seConnecter(candidatEmail);

        entrepriseEmail = "smoke.entreprise." + suffix + "@bss.test";
        Rep<Map<String, Object>> entreprise = poster("/api/auth/inscription/entreprise", null,
                corps("email", entrepriseEmail, "motDePasse", MOT_DE_PASSE,
                        "nomOfficiel", "Entreprise Smoke " + suffix, "nomCommercial", "Smoke SARL",
                        "telephone", "+25779000003", "adresse", "Bujumbura", "codeLangue", "FR"));
        assertEquals(201, entreprise.statut(), message(entreprise));
        entrepriseToken = seConnecter(entrepriseEmail);
    }

    @Test
    @Order(1)
    void moduleA_authentificationEtRbac() {
        Rep<Map<String, Object>> mauvais = poster("/api/auth/connexion", null,
                corps("email", citoyenEmail, "motDePasse", "MauvaisMotDePasse!"));
        assertEquals(401, mauvais.statut(), message(mauvais));

        Rep<Map<String, Object>> moi = obtenir("/api/auth/moi", citoyenToken);
        assertEquals(200, moi.statut(), message(moi));
        assertEquals(citoyenEmail, moi.corps().get("email"));

        Rep<Map<String, Object>> interdit = obtenir("/api/admin/institutions", citoyenToken);
        assertEquals(403, interdit.statut(), message(interdit));

        Rep<List<Map<String, Object>>> institutions = obtenirListe("/api/institutions", citoyenToken);
        assertEquals(200, institutions.statut(), message(institutions));
        assertNotNull(institutions.corps());

        Rep<List<Map<String, Object>>> utilisateurs = obtenirListe("/api/utilisateurs", adminToken);
        assertEquals(200, utilisateurs.statut(), message(utilisateurs));
        assertNotNull(utilisateurs.corps());
    }

    @Test
    @Order(2)
    void moduleB_geographieEtProfils() {
        Rep<List<Map<String, Object>>> provinces = obtenirListe("/api/public/geographie/provinces", null);
        assertEquals(200, provinces.statut(), message(provinces));
        assertFalse(provinces.corps().isEmpty());

        Rep<Map<String, Object>> localisation = echanger("/api/citoyens/moi/localisation", "PUT",
                citoyenToken, corps("provinceId", provinceId, "communeId", communeId,
                        "zoneId", zoneId, "collineId", collineId));
        assertEquals(200, localisation.statut(), message(localisation));
        assertEquals(collineId, nombre(localisation.corps(), "collineId"));

        Rep<Map<String, Object>> competence = poster("/api/citoyens/moi/competences", citoyenToken,
                corps("libelle", "Developpement Java", "niveau", "AVANCE"));
        assertEquals(201, competence.statut(), message(competence));

        Rep<List<Map<String, Object>>> competences = obtenirListe("/api/citoyens/moi/competences", citoyenToken);
        assertEquals(200, competences.statut(), message(competences));
        assertTrue(competences.corps().stream().anyMatch(c -> "Developpement Java".equals(c.get("libelle"))));

        Rep<Map<String, Object>> profilEntreprise = obtenir("/api/entreprises/moi", entrepriseToken);
        assertEquals(200, profilEntreprise.statut(), message(profilEntreprise));
        long entrepriseId = nombre(profilEntreprise.corps(), "id");

        Rep<Map<String, Object>> verification = poster("/api/entreprises/" + entrepriseId + "/verifications",
                adminToken, corps("resultat", "CONFORME", "observations", "Dossier conforme"));
        assertEquals(200, verification.statut(), message(verification));

        Rep<Map<String, Object>> decision = poster("/api/entreprises/" + entrepriseId + "/decisions",
                adminToken, corps("decision", "APPROUVEE", "motif", "Verification validee"));
        assertEquals(200, decision.statut(), message(decision));
        assertEquals("VERIFIEE", decision.corps().get("statutVerification"));
    }

    @Test
    @Order(3)
    void moduleC_servicesPublicsEtProcedures() {
        Rep<Map<String, Object>> categorie = poster("/api/categories-services", adminToken,
                corps("code", "G" + suffix, "libelle", "Categorie Smoke"));
        assertEquals(201, categorie.statut(), message(categorie));
        long categorieId = nombre(categorie.corps(), "id");

        Rep<Map<String, Object>> service = poster("/api/services", adminToken,
                corps("institutionId", institutionId, "categorieId", categorieId,
                        "nom", "Service Smoke " + suffix, "description", "Service de test",
                        "cout", 1000, "devise", "BIF"));
        assertEquals(201, service.statut(), message(service));
        long serviceId = nombre(service.corps(), "id");

        Rep<Map<String, Object>> publication = echanger("/api/services/" + serviceId + "/statut?statut=PUBLIE",
                "PATCH", adminToken, null);
        assertEquals(200, publication.statut(), message(publication));
        assertEquals("PUBLIE", publication.corps().get("statut"));

        Rep<List<Map<String, Object>>> publics = obtenirListe("/api/public/services?institutionId=" + institutionId, null);
        assertEquals(200, publics.statut(), message(publics));
        assertTrue(publics.corps().stream().anyMatch(s -> nombre(s, "id") == serviceId));

        Rep<Map<String, Object>> procedure = poster("/api/services/" + serviceId + "/procedures", adminToken,
                corps("titre", "Procedure Smoke", "description", "Procedure de test",
                        "delaiTraitement", "5 jours", "cout", 500, "devise", "BIF"));
        assertEquals(201, procedure.statut(), message(procedure));
        long procedureId = nombre(procedure.corps(), "id");

        Rep<Map<String, Object>> etape = poster("/api/procedures/" + procedureId + "/etapes", adminToken,
                corps("ordreAffichage", 1, "titre", "Depot du dossier", "description", "Deposer les documents"));
        assertEquals(201, etape.statut(), message(etape));

        Rep<Map<String, Object>> exigence = poster("/api/procedures/" + procedureId + "/exigences", adminToken,
                corps("libelle", "Piece d'identite", "description", "Carte nationale", "estObligatoire", true));
        assertEquals(201, exigence.statut(), message(exigence));

        Rep<Map<String, Object>> publicationProcedure = echanger(
                "/api/procedures/" + procedureId + "/statut?statut=PUBLIE", "PATCH", adminToken, null);
        assertEquals(200, publicationProcedure.statut(), message(publicationProcedure));

        Rep<List<Map<String, Object>>> proceduresPubliques = obtenirListe(
                "/api/public/services/" + serviceId + "/procedures", null);
        assertEquals(200, proceduresPubliques.statut(), message(proceduresPubliques));
        assertTrue(proceduresPubliques.corps().stream().anyMatch(p -> nombre(p, "id") == procedureId));

        Rep<Map<String, Object>> detailProcedure = obtenir("/api/public/procedures/" + procedureId, null);
        assertEquals(200, detailProcedure.statut(), message(detailProcedure));
        assertNotNull(detailProcedure.corps().get("etapes"));

        Rep<Map<String, Object>> information = poster("/api/informations", adminToken,
                corps("institutionId", institutionId, "titre", "Information Smoke",
                        "contenu", "Contenu officiel", "typeInformation", "ANNONCE", "statut", "PUBLIE"));
        assertEquals(201, information.statut(), message(information));

        Rep<List<Map<String, Object>>> informations = obtenirListe(
                "/api/public/informations?institutionId=" + institutionId, null);
        assertEquals(200, informations.statut(), message(informations));
        assertFalse(informations.corps().isEmpty());
    }

    @Test
    @Order(4)
    void moduleD_demandeAdministrateurPublic() {
        Rep<Map<String, Object>> demande = poster("/api/admin-public/demandes", candidatToken,
                corps("institutionId", institutionId, "fonction", "Agent public",
                        "serviceDepartement", "Service informatique",
                        "telephoneProfessionnel", "+25779000010",
                        "emailProfessionnel", "agent." + suffix + "@bss.test",
                        "responsabilites", "Gestion des services"));
        assertEquals(201, demande.statut(), message(demande));
        long demandeId = nombre(demande.corps(), "id");
        assertEquals("EN_ATTENTE", demande.corps().get("statut"));

        Rep<List<Map<String, Object>>> demandesAdmin = obtenirListe("/api/admin-public/demandes", adminToken);
        assertEquals(200, demandesAdmin.statut(), message(demandesAdmin));
        assertTrue(demandesAdmin.corps().stream().anyMatch(d -> nombre(d, "id") == demandeId));

        Rep<Map<String, Object>> verification = poster(
                "/api/admin-public/demandes/" + demandeId + "/verifications", adminToken,
                corps("resultat", "CONFORME", "observations", "Dossier complet"));
        assertEquals(200, verification.statut(), message(verification));
        assertEquals("EN_EXAMEN", verification.corps().get("statut"));

        Rep<Map<String, Object>> decision = poster("/api/admin-public/demandes/" + demandeId + "/decisions",
                adminToken, corps("decision", "APPROUVEE", "motif", "Profil valide"));
        assertEquals(200, decision.statut(), message(decision));
        assertEquals("APPROUVEE", decision.corps().get("statut"));

        String nouveauJeton = seConnecter(candidatEmail);
        Rep<Map<String, Object>> moi = obtenir("/api/auth/moi", nouveauJeton);
        assertEquals(200, moi.statut(), message(moi));
        List<?> roles = (List<?>) moi.corps().get("roles");
        assertTrue(roles.contains("PUBLIC_AGENT"));

        Rep<Map<String, Object>> profil = obtenir("/api/admin-public/moi", nouveauJeton);
        assertEquals(200, profil.statut(), message(profil));
        assertEquals(institutionId, nombre(profil.corps(), "institutionId"));
    }

    @Test
    @Order(5)
    void moduleE_assistanceEtHistorique() {
        Rep<Map<String, Object>> demande = poster("/api/assistance/demandes", citoyenToken,
                corps("typeDemande", "QUESTION", "titre", "Question smoke",
                        "description", "Comment obtenir un acte de naissance ?",
                        "institutionId", institutionId));
        assertEquals(201, demande.statut(), message(demande));
        long demandeId = nombre(demande.corps(), "id");
        assertNotNull(demande.corps().get("reference"));

        Rep<List<Map<String, Object>>> mesDemandes = obtenirListe("/api/assistance/demandes/moi", citoyenToken);
        assertEquals(200, mesDemandes.statut(), message(mesDemandes));
        assertTrue(mesDemandes.corps().stream().anyMatch(d -> nombre(d, "id") == demandeId));

        Rep<Map<String, Object>> messageCitoyen = poster(
                "/api/assistance/demandes/moi/" + demandeId + "/messages", citoyenToken,
                corps("contenu", "Merci de me repondre", "estInterne", false));
        assertEquals(201, messageCitoyen.statut(), message(messageCitoyen));

        Rep<Map<String, Object>> messageAdmin = poster(
                "/api/assistance/demandes/" + demandeId + "/messages", adminToken,
                corps("contenu", "Nous traitons votre demande", "estInterne", true));
        assertEquals(201, messageAdmin.statut(), message(messageAdmin));

        Rep<Map<String, Object>> enCours = echanger(
                "/api/assistance/demandes/" + demandeId + "/statut", "PATCH", adminToken,
                corps("statut", "EN_COURS"));
        assertEquals(200, enCours.statut(), message(enCours));

        Rep<Map<String, Object>> resolue = echanger(
                "/api/assistance/demandes/" + demandeId + "/statut", "PATCH", adminToken,
                corps("statut", "RESOLUE"));
        assertEquals(200, resolue.statut(), message(resolue));
        assertEquals("RESOLUE", resolue.corps().get("statut"));

        Rep<List<Map<String, Object>>> historique = obtenirListe(
                "/api/assistance/demandes/" + demandeId + "/historique", adminToken);
        assertEquals(200, historique.statut(), message(historique));
        assertTrue(historique.corps().size() >= 2);

        Rep<Map<String, Object>> detail = obtenir("/api/assistance/demandes/" + demandeId, adminToken);
        assertEquals(200, detail.statut(), message(detail));
        assertNotNull(detail.corps().get("messages"));
        assertNotNull(detail.corps().get("historique"));
    }

    @Test
    @Order(6)
    void moduleF_documentsCmsAuditEtLangues() {
        Rep<Map<String, Object>> accueilEnAttente = obtenir("/api/public/cms/pages/ACCUEIL", null);
        assertEquals(404, accueilEnAttente.statut(), message(accueilEnAttente));

        Rep<List<Map<String, Object>>> pagesAdministration = obtenirListe("/api/cms/pages", adminToken);
        assertEquals(200, pagesAdministration.statut(), message(pagesAdministration));
        Map<String, Object> accueil = pagesAdministration.corps().stream()
                .filter(page -> "ACCUEIL".equalsIgnoreCase(String.valueOf(page.get("code"))))
                .findFirst()
                .orElseThrow();
        long accueilId = nombre(accueil, "id");

        Rep<Map<String, Object>> accueilDetail = obtenir("/api/cms/pages/" + accueilId, adminToken);
        assertEquals(200, accueilDetail.statut(), message(accueilDetail));
        assertNotNull(accueilDetail.corps().get("sections"));

        Rep<Map<String, Object>> publicationAccueil = echanger(
                "/api/cms/pages/" + accueilId + "/statut?statut=PUBLIE",
                "PATCH", adminToken, null);
        assertEquals(200, publicationAccueil.statut(), message(publicationAccueil));

        Rep<Map<String, Object>> accueilPublie = obtenir("/api/public/cms/pages/accueil", null);
        assertEquals(200, accueilPublie.statut(), message(accueilPublie));
        assertEquals("ACCUEIL", accueilPublie.corps().get("page") == null
                ? null
                : ((Map<String, Object>) accueilPublie.corps().get("page")).get("code"));

        Rep<Map<String, Object>> document = televerserDocument(citoyenToken, typeDocumentId,
                "smoke.txt", "Contenu du document smoke");
        assertEquals(201, document.statut(), message(document));
        long documentId = nombre(document.corps(), "id");
        assertEquals("DISPONIBLE", document.corps().get("statut"));

        Rep<List<Map<String, Object>>> mesDocuments = obtenirListe("/api/documents/moi", citoyenToken);
        assertEquals(200, mesDocuments.statut(), message(mesDocuments));
        assertTrue(mesDocuments.corps().stream().anyMatch(d -> nombre(d, "id") == documentId));

        Rep<byte[]> telechargement = telecharger("/api/documents/" + documentId + "/telecharger", citoyenToken);
        assertEquals(200, telechargement.statut());
        assertEquals("Contenu du document smoke", new String(telechargement.corps(), StandardCharsets.UTF_8));

        Role roleCitoyen = roleRepository.findByCode(CodeRole.CITOYEN).orElseThrow();
        Rep<Map<String, Object>> regle = poster("/api/regles-acces-documents", adminToken,
                corps("typeDocumentId", typeDocumentId, "roleId", roleCitoyen.getId(),
                        "action", "TELECHARGER", "estAutorise", true));
        assertEquals(201, regle.statut(), message(regle));

        String codePage = "smoke-page-" + suffix;
        Rep<Map<String, Object>> page = poster("/api/cms/pages", adminToken,
                corps("code", codePage, "titre", "Page Smoke"));
        assertEquals(201, page.statut(), message(page));
        long pageId = nombre(page.corps(), "id");

        Rep<Map<String, Object>> section = poster("/api/cms/pages/" + pageId + "/sections", adminToken,
                corps("code", "hero", "titre", "Bienvenue", "contenu", "Contenu CMS",
                        "ordreAffichage", 1, "estVisible", true));
        assertEquals(201, section.statut(), message(section));
        long sectionId = nombre(section.corps(), "id");

        Rep<Map<String, Object>> carte = poster("/api/cms/sections/" + sectionId + "/cartes", adminToken,
                corps("titre", "Carte smoke", "description", "Description", "lien", "/services",
                        "ordreAffichage", 1));
        assertEquals(201, carte.statut(), message(carte));

        Rep<Map<String, Object>> publicationPage = echanger(
                "/api/cms/pages/" + pageId + "/statut?statut=PUBLIE", "PATCH", adminToken, null);
        assertEquals(200, publicationPage.statut(), message(publicationPage));

        Rep<List<Map<String, Object>>> pagesPubliques = obtenirListe("/api/public/cms/pages", null);
        assertEquals(200, pagesPubliques.statut(), message(pagesPubliques));
        assertTrue(pagesPubliques.corps().stream().anyMatch(p -> codePage.equals(p.get("code"))));

        Rep<Map<String, Object>> pagePublique = obtenir("/api/public/cms/pages/" + codePage, null);
        assertEquals(200, pagePublique.statut(), message(pagePublique));
        assertNotNull(pagePublique.corps().get("sections"));

        Rep<List<Map<String, Object>>> langues = obtenirListe("/api/public/langues", null);
        assertEquals(200, langues.statut(), message(langues));
        assertFalse(langues.corps().isEmpty());

        String cle = "smoke.cle." + suffix;
        Rep<Map<String, Object>> traduction = poster("/api/traductions", adminToken,
                corps("cle", cle, "langueCode", "FR", "texte", "Texte traduit",
                        "contexte", "test"));
        assertEquals(201, traduction.statut(), message(traduction));

        Rep<Map<String, Object>> traduit = obtenir("/api/public/traductions/FR/" + cle, null);
        assertEquals(200, traduit.statut(), message(traduit));
        assertEquals("Texte traduit", traduit.corps().get("texte"));

        Rep<List<Map<String, Object>>> journaux = obtenirListe("/api/audit/journaux", adminToken);
        assertEquals(200, journaux.statut(), message(journaux));
        assertFalse(journaux.corps().isEmpty());

        Rep<List<Map<String, Object>>> notifications = obtenirListe("/api/notifications", citoyenToken);
        assertEquals(200, notifications.statut(), message(notifications));
        assertFalse(notifications.corps().isEmpty());
    }

    @Test
    @Order(7)
    void moduleA_inscriptionUnifieeTroisChoix() {
        Rep<List<Map<String, Object>>> options = obtenirListe("/api/auth/inscription/options", null);
        assertEquals(200, options.statut(), message(options));
        assertEquals(3, options.corps().size());
        assertTrue(options.corps().stream().noneMatch(
                option -> "SUPER_ADMIN".equals(option.get("type"))));

        String emailAgent = "agent.signup." + suffix + "@bss.test";
        Rep<Map<String, Object>> inscription = poster("/api/auth/inscription", null,
                corps("typeCompte", "PUBLIC_AGENT",
                        "agentPublic", corps(
                                "email", emailAgent,
                                "motDePasse", MOT_DE_PASSE,
                                "prenom", "Agent",
                                "nom", "Smoke",
                                "telephone", "+25779000011",
                                "institutionId", institutionId,
                                "fonction", "Agent public",
                                "serviceDepartement", "Service informatique",
                                "codeLangue", "FR")));
        assertEquals(201, inscription.statut(), message(inscription));
        assertEquals("EN_ATTENTE", inscription.corps().get("statutDemande"));

        String jetonAgent = seConnecter(emailAgent);
        Rep<Map<String, Object>> moi = obtenir("/api/auth/moi", jetonAgent);
        assertEquals(200, moi.statut(), message(moi));
        List<?> roles = (List<?>) moi.corps().get("roles");
        assertTrue(roles == null || roles.isEmpty());
    }

    private void creerUtilisateurAvecRole(String email, CodeRole codeRole) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setAdresseEmail(email);
        utilisateur.setMotDePasse(passwordEncoder.encode(MOT_DE_PASSE));
        utilisateur.setStatutCompte(StatutCompte.ACTIF);
        utilisateur.setEstSupprime(false);
        utilisateur = utilisateurRepository.save(utilisateur);

        Role role = roleRepository.findByCode(codeRole)
                .orElseThrow(() -> new IllegalStateException("Role de test manquant: " + codeRole));
        UtilisateurRole attribution = new UtilisateurRole();
        attribution.setUtilisateur(utilisateur);
        attribution.setRole(role);
        utilisateurRoleRepository.save(attribution);
    }

    private String seConnecter(String email) {
        Rep<Map<String, Object>> reponse = poster("/api/auth/connexion", null,
                corps("email", email, "motDePasse", MOT_DE_PASSE));
        assertEquals(200, reponse.statut(), message(reponse));
        String jeton = (String) reponse.corps().get("jeton");
        assertNotNull(jeton);
        return jeton;
    }

    private Rep<Map<String, Object>> poster(String chemin, String jeton, Object corps) {
        return echanger(chemin, "POST", jeton, corps);
    }

    private Rep<Map<String, Object>> echanger(String chemin, String methode, String jeton, Object corps) {
        String json = corps == null ? null : ecrire(corps);
        HttpResponse<String> reponse = envoyer(chemin, methode, jeton, json, "application/json");
        Map<String, Object> data = reponse.body() == null || reponse.body().isBlank()
                ? Map.of() : lireMap(reponse.body());
        return new Rep<>(reponse.statusCode(), data, reponse.body());
    }

    private Rep<Map<String, Object>> obtenir(String chemin, String jeton) {
        return echanger(chemin, "GET", jeton, null);
    }

    private Rep<List<Map<String, Object>>> obtenirListe(String chemin, String jeton) {
        HttpResponse<String> reponse = envoyer(chemin, "GET", jeton, null, null);
        List<Map<String, Object>> data = reponse.body() == null || reponse.body().isBlank()
                ? List.of() : lireListe(reponse.body());
        return new Rep<>(reponse.statusCode(), data, reponse.body());
    }

    private Rep<byte[]> telecharger(String chemin, String jeton) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(base + chemin)).GET();
        if (jeton != null) {
            builder.header("Authorization", "Bearer " + jeton);
        }
        try {
            HttpResponse<byte[]> reponse = client.send(builder.build(), HttpResponse.BodyHandlers.ofByteArray());
            return new Rep<>(reponse.statusCode(), reponse.body(), null);
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    private Rep<Map<String, Object>> televerserDocument(String jeton, long typeDocumentId,
                                                        String nomFichier, String contenu) {
        String boundary = "----bss" + UUID.randomUUID().toString().replace("-", "");
        String multipart = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"fichier\"; filename=\"" + nomFichier + "\"\r\n"
                + "Content-Type: text/plain\r\n\r\n"
                + contenu + "\r\n"
                + "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"typeDocumentId\"\r\n\r\n"
                + typeDocumentId + "\r\n"
                + "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"nomOriginal\"\r\n\r\n"
                + nomFichier + "\r\n"
                + "--" + boundary + "--\r\n";

        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(base + "/api/documents"))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(multipart, StandardCharsets.UTF_8));
        if (jeton != null) {
            builder.header("Authorization", "Bearer " + jeton);
        }
        try {
            HttpResponse<String> reponse = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            Map<String, Object> data = reponse.body() == null || reponse.body().isBlank()
                    ? Map.of() : lireMap(reponse.body());
            return new Rep<>(reponse.statusCode(), data, reponse.body());
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    private HttpResponse<String> envoyer(String chemin, String methode, String jeton,
                                         String corps, String contentType) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(base + chemin))
                .header("Accept", "application/json")
                .method(methode, corps == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(corps, StandardCharsets.UTF_8));
        if (jeton != null) {
            builder.header("Authorization", "Bearer " + jeton);
        }
        if (contentType != null) {
            builder.header("Content-Type", contentType);
        }
        try {
            return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    private String ecrire(Object corps) {
        try {
            return mapper.writeValueAsString(corps);
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    private Map<String, Object> lireMap(String json) {
        try {
            return mapper.readValue(json, new TypeReference<Map<String, Object>>() {
            });
        } catch (Exception ex) {
            throw new IllegalStateException("Reponse JSON invalide: " + json, ex);
        }
    }

    private List<Map<String, Object>> lireListe(String json) {
        try {
            return mapper.readValue(json, new TypeReference<List<Map<String, Object>>>() {
            });
        } catch (Exception ex) {
            throw new IllegalStateException("Reponse JSON invalide: " + json, ex);
        }
    }

    private static Map<String, Object> corps(Object... paires) {
        Map<String, Object> corps = new LinkedHashMap<>();
        for (int i = 0; i < paires.length; i += 2) {
            corps.put((String) paires[i], paires[i + 1]);
        }
        return corps;
    }

    private static long nombre(Map<String, Object> corps, String cle) {
        return ((Number) corps.get(cle)).longValue();
    }

    private static String message(Rep<?> reponse) {
        return "Statut inattendu: " + reponse.statut() + " corps=" + reponse.brut();
    }

    private record Rep<T>(int statut, T corps, String brut) {
    }
}
