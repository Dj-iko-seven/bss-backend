package bi.bss.backend;

import bi.bss.backend.enums.CodeRole;
import bi.bss.backend.enums.StatutCompte;
import bi.bss.backend.institution.repository.InstitutionPubliqueRepository;
import bi.bss.backend.securite.entity.Role;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.entity.UtilisateurRole;
import bi.bss.backend.securite.repository.RoleRepository;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import bi.bss.backend.securite.repository.UtilisateurRoleRepository;
import bi.bss.backend.securite.security.JwtService;
import bi.bss.backend.securite.service.SessionService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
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
class InstitutionAdminIntegrationTests extends AbstractIntegrationTest {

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
    private InstitutionPubliqueRepository institutionPubliqueRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private SessionService sessionService;

    private String base;
    private String suffix;
    private String superAdminToken;
    private String aliasSuperAdminToken;
    private String agentToken;
    private String citoyenToken;

    @BeforeAll
    void initialiser() {
        base = "http://127.0.0.1:" + port;
        suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String emailSuperAdmin = "inst.admin." + suffix + "@bss.test";
        superAdminToken = creerToken(emailSuperAdmin, CodeRole.SUPER_ADMIN);
        aliasSuperAdminToken = creerTokenAvecAliasAncien(emailSuperAdmin);
        agentToken = creerToken("inst.agent." + suffix + "@bss.test", CodeRole.PUBLIC_AGENT);
        citoyenToken = creerToken("inst.citoyen." + suffix + "@bss.test", CodeRole.CITOYEN);
    }

    @Test
    void utilisateurNonSuperAdminRecoit403SurAdministration() {
        Map<String, Object> corps = requeteCreation("INST_REFUS_" + suffix, "Institution refuse");

        assertEquals(403, echanger("POST", "/api/admin/institutions", agentToken, corps).statut());
        assertEquals(403, echanger("POST", "/api/admin/institutions", citoyenToken, corps).statut());
        assertEquals(403, echanger("GET", "/api/admin/institutions", agentToken, null).statut());
        assertEquals(403, echanger("GET", "/api/admin/institutions", citoyenToken, null).statut());
        assertEquals(401, echanger("POST", "/api/admin/institutions", null, corps).statut());
    }

    @Test
    void superAdminCreeNormaliseEtListeAvecFiltres() {
        String code = "inst_sante_" + suffix;
        Rep reponse = echanger("POST", "/api/admin/institutions", superAdminToken,
                requeteCreation(code, "Ministere de la Sante " + suffix));
        assertEquals(201, reponse.statut(), reponse.brut());
        Map<String, Object> cree = reponse.corps();
        String codeNormalise = code.toUpperCase();
        assertEquals(codeNormalise, cree.get("code"));
        assertEquals("ACTIVE", cree.get("status"));
        String id = String.valueOf(cree.get("id"));
        assertNotNull(UUID.fromString(id));

        assertTrue(institutionPubliqueRepository.findByInstitutionId(UUID.fromString(id)).isPresent());
        assertNotNull(cree.get("institutionPubliqueId"));

        Rep doublon = echanger("POST", "/api/admin/institutions", superAdminToken,
                requeteCreation("  " + codeNormalise + " ", "Doublon"));
        assertEquals(409, doublon.statut(), doublon.brut());

        Rep liste = echanger("GET",
                "/api/admin/institutions?status=ACTIVE&search=" + codeNormalise + "&page=0&size=10",
                superAdminToken, null);
        assertEquals(200, liste.statut(), liste.brut());
        List<Map<String, Object>> contenu = contenu(liste.corps());
        assertTrue(contenu.stream().anyMatch(item -> id.equals(item.get("id"))));

        Rep listeFiltreeVide = echanger("GET",
                "/api/admin/institutions?status=INACTIVE&search=" + codeNormalise,
                superAdminToken, null);
        assertEquals(200, listeFiltreeVide.statut(), listeFiltreeVide.brut());
        assertTrue(contenu(listeFiltreeVide.corps()).isEmpty());

        Rep legere = echanger("GET", "/api/institutions", citoyenToken, null);
        assertEquals(200, legere.statut(), legere.brut());
        assertTrue(legere.corpsListe().stream().anyMatch(item ->
                id.equals(item.get("id"))
                        && codeNormalise.equals(item.get("code"))
                        && "ACTIVE".equals(item.get("status"))
                        && item.containsKey("name")));

        Rep modification = echanger("PUT", "/api/admin/institutions/" + id, superAdminToken,
                corps("name", "Ministere de la Sante Modifie " + suffix, "status", "INACTIVE"));
        assertEquals(200, modification.statut(), modification.brut());
        assertEquals("INACTIVE", modification.corps().get("status"));

        Rep apresModification = echanger("GET", "/api/institutions", citoyenToken, null);
        assertFalse(apresModification.corpsListe().stream().anyMatch(item -> id.equals(item.get("id"))));
    }

    @Test
    void ancienJwtAvecAliasSuperAdministrateurEstNormaliseEtResteCompatible() {
        assertEquals(CodeRole.SUPER_ADMIN, CodeRole.depuis("SUPER_ADMINISTRATEUR"));
        assertEquals(CodeRole.SUPER_ADMIN, CodeRole.depuis("ROLE_SUPER_ADMINISTRATEUR"));

        Rep moi = echanger("GET", "/api/auth/moi", aliasSuperAdminToken, null);
        assertEquals(200, moi.statut(), moi.brut());
        List<?> roles = (List<?>) moi.corps().get("roles");
        assertTrue(roles.contains("SUPER_ADMIN"), moi.brut());
        assertFalse(roles.contains("SUPER_ADMINISTRATEUR"), moi.brut());

        Rep invalide = echanger("POST", "/api/admin/institutions", aliasSuperAdminToken,
                corps("code", "", "name", "Institution", "type", "MINISTERE",
                        "contactEmail", "pas-un-email"));
        assertEquals(400, invalide.statut(), invalide.brut());

        Rep reponse = echanger("POST", "/api/admin/institutions", aliasSuperAdminToken,
                requeteCreation("alias_inst_" + suffix, "Institution Alias " + suffix));
        assertEquals(201, reponse.statut(), reponse.brut());
        assertEquals("ALIAS_INST_" + suffix.toUpperCase(), reponse.corps().get("code"));
    }

    @Test
    void referentielSignaleUniquementLesInstitutionsAjouteesParLeSuperAdmin() {
        Rep avant = echanger("GET", "/api/public/institutions/referentiel", null, null);
        assertEquals(200, avant.statut(), avant.brut());
        assertTrue(avant.corpsListe().stream().anyMatch(item ->
                "MIN_SANTE".equals(item.get("code")) && Boolean.FALSE.equals(item.get("disponible"))));

        Rep cree = echanger("POST", "/api/admin/institutions", superAdminToken,
                requeteCreation("min_sante", "Ministere de la Sante"));
        assertEquals(201, cree.statut(), cree.brut());
        String id = String.valueOf(cree.corps().get("id"));

        Rep apres = echanger("GET", "/api/public/institutions/referentiel", null, null);
        assertEquals(200, apres.statut(), apres.brut());
        assertTrue(apres.corpsListe().stream().anyMatch(item ->
                "MIN_SANTE".equals(item.get("code"))
                        && Boolean.TRUE.equals(item.get("disponible"))
                        && id.equals(item.get("id"))));
        assertTrue(apres.corpsListe().stream().anyMatch(item ->
                "PRESIDENCE".equals(item.get("code")) && Boolean.FALSE.equals(item.get("disponible"))));
    }

    private String creerToken(String email, CodeRole codeRole) {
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

        Rep connexion = echanger("POST", "/api/auth/connexion", null,
                corps("email", email, "motDePasse", MOT_DE_PASSE));
        assertEquals(200, connexion.statut(), connexion.brut());
        return String.valueOf(connexion.corps().get("jeton"));
    }

    private String creerTokenAvecAliasAncien(String email) {
        Utilisateur utilisateur = utilisateurRepository.findByAdresseEmail(email)
                .orElseThrow(() -> new IllegalStateException("Utilisateur de test manquant: " + email));
        JwtService.JetonGenere jeton = jwtService.generer(
                utilisateur,
                List.of("SUPER_ADMINISTRATEUR", "ROLE_SUPER_ADMINISTRATEUR"),
                List.of("UTILISATEUR_CONSULTER", "UTILISATEUR_MODIFIER"));
        sessionService.ouvrir(utilisateur, jeton, "127.0.0.1", "test-ancien-token");
        return jeton.jeton();
    }

    private Map<String, Object> requeteCreation(String code, String name) {
        return corps("code", code, "name", name, "type", "MINISTERE",
                "contactEmail", "contact." + suffix + "@bss.test",
                "contactPhone", "+25779000099",
                "address", "Bujumbura");
    }

    private Rep echanger(String methode, String chemin, String jeton, Object corps) {
        String json = corps == null ? null : ecrire(corps);
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(base + chemin))
                .header("Accept", "application/json")
                .method(methode, corps == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8));
        if (jeton != null) {
            builder.header("Authorization", "Bearer " + jeton);
        }
        if (json != null) {
            builder.header("Content-Type", "application/json");
        }
        try {
            HttpResponse<String> reponse = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            String brut = reponse.body();
            Map<String, Object> map = Map.of();
            List<Map<String, Object>> liste = List.of();
            if (brut != null && !brut.isBlank()) {
                String nettoye = brut.trim();
                if (nettoye.startsWith("[")) {
                    liste = mapper.readValue(nettoye, new TypeReference<>() {
                    });
                } else {
                    map = mapper.readValue(nettoye, new TypeReference<>() {
                    });
                }
            }
            return new Rep(reponse.statusCode(), map, liste, brut);
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> contenu(Map<String, Object> page) {
        return (List<Map<String, Object>>) page.get("content");
    }

    private String ecrire(Object corps) {
        try {
            return mapper.writeValueAsString(corps);
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static Map<String, Object> corps(Object... paires) {
        Map<String, Object> resultat = new LinkedHashMap<>();
        for (int i = 0; i < paires.length; i += 2) {
            resultat.put((String) paires[i], paires[i + 1]);
        }
        return resultat;
    }

    private record Rep(int statut, Map<String, Object> corps, List<Map<String, Object>> corpsListe, String brut) {
    }
}
