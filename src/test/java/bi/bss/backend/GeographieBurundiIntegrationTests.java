package bi.bss.backend;

import bi.bss.backend.geographie.entity.Colline;
import bi.bss.backend.geographie.entity.Commune;
import bi.bss.backend.geographie.entity.Province;
import bi.bss.backend.geographie.entity.Zone;
import bi.bss.backend.geographie.repository.CollineRepository;
import bi.bss.backend.geographie.repository.CommuneRepository;
import bi.bss.backend.geographie.repository.ProvinceRepository;
import bi.bss.backend.geographie.repository.ZoneRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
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

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestRoleInitializer.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class GeographieBurundiIntegrationTests {

    private static final String MOT_DE_PASSE = "MotDePasse123!";

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient client = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    @Autowired
    private ProvinceRepository provinceRepository;
    @Autowired
    private CommuneRepository communeRepository;
    @Autowired
    private ZoneRepository zoneRepository;
    @Autowired
    private CollineRepository collineRepository;

    private String base;
    private String suffix;
    private long provinceP1;
    private long provinceP2;
    private long provinceEtranger;
    private long communeC1;
    private long communeC2;
    private long communeEtranger;
    private long zoneZ1;
    private long zoneZ2;
    private long zoneZ3;
    private long collineH1;
    private long collineH2;
    private long collineH3;

    @BeforeAll
    void initialiserLesDonnees() {
        base = "http://127.0.0.1:" + port;
        suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String code = suffix.substring(0, 4);

        provinceP1 = creerProvince("T1" + code, "Buhumuza Test", "BI").getId();
        provinceP2 = creerProvince("T2" + code, "Bujumbura Test", "BI").getId();
        provinceEtranger = creerProvince("TE" + code, "Province Etrangere", "CD").getId();

        communeC1 = creerCommune(provinceP1, "C1" + code, "Butaganzwa Test", "BI").getId();
        communeC2 = creerCommune(provinceP2, "C2" + code, "Bubanza Test", "BI").getId();
        communeEtranger = creerCommune(provinceEtranger, "CE" + code, "Commune Etrangere", "CD").getId();

        zoneZ1 = creerZone(communeC1, "Z1" + code, "Bisinde Test", "BI").getId();
        zoneZ2 = creerZone(communeC1, "Z2" + code, "Bugarama Test", "BI").getId();
        zoneZ3 = creerZone(communeC2, "Z3" + code, "Kanyosha Test", "BI").getId();

        collineH1 = creerColline(zoneZ1, "H1" + code, "Bisinde Colline Test", "BI").getId();
        collineH2 = creerColline(zoneZ2, "H2" + code, "Bugarama Colline Test", "BI").getId();
        collineH3 = creerColline(zoneZ3, "H3" + code, "Kanyosha Colline Test", "BI").getId();
    }

    @Test
    void lecturePubliqueListeUniquementLeBurundi() {
        HttpResponse<String> rep = envoyer("/api/geo/provinces", "GET", null, null);
        assertEquals(200, rep.statusCode(), rep.body());
        List<Map<String, Object>> provinces = lireListe(rep.body());
        assertTrue(provinces.stream().allMatch(p -> "BI".equals(p.get("countryCode"))));
        assertTrue(provinces.stream().anyMatch(p -> nombre(p, "id") == provinceP1));
        assertTrue(provinces.stream().noneMatch(p -> nombre(p, "id") == provinceEtranger));

        HttpResponse<String> legacy = envoyer("/api/public/geographie/provinces", "GET", null, null);
        assertEquals(200, legacy.statusCode(), legacy.body());
        assertTrue(lireListe(legacy.body()).stream().allMatch(p -> "BI".equals(p.get("countryCode"))));
    }

    @Test
    void cascadeStricteEt404ParentAbsent() {
        List<Map<String, Object>> communes = lireListe(
                envoyer("/api/geo/provinces/" + provinceP1 + "/communes", "GET", null, null).body());
        assertEquals(List.of(communeC1), communes.stream().map(this::nombre).toList());
        assertTrue(communes.stream().allMatch(c -> "BI".equals(c.get("countryCode"))));

        assertEquals(200, envoyer("/api/geo/communes?provinceId=" + provinceP1, "GET", null, null).statusCode());
        assertEquals(400, envoyer("/api/geo/communes", "GET", null, null).statusCode());
        assertEquals(404, envoyer("/api/geo/provinces/999999999/communes", "GET", null, null).statusCode());
        assertEquals(404, envoyer("/api/geo/communes?provinceId=999999999", "GET", null, null).statusCode());

        List<Map<String, Object>> zones = lireListe(
                envoyer("/api/geo/communes/" + communeC1 + "/zones", "GET", null, null).body());
        assertEquals(2, zones.size());
        assertTrue(zones.stream().allMatch(z -> nombre(z, "communeId") == communeC1
                && "BI".equals(z.get("countryCode"))));
        assertEquals(200, envoyer("/api/geo/zones?communeId=" + communeC1, "GET", null, null).statusCode());
        assertEquals(404, envoyer("/api/geo/communes/999999999/zones", "GET", null, null).statusCode());

        List<Map<String, Object>> collines = lireListe(
                envoyer("/api/geo/zones/" + zoneZ1 + "/collines", "GET", null, null).body());
        assertEquals(List.of(collineH1), collines.stream().map(this::nombre).toList());
        assertTrue(collines.stream().allMatch(c -> "BI".equals(c.get("countryCode"))));
        assertEquals(200, envoyer("/api/geo/collines?zoneId=" + zoneZ1, "GET", null, null).statusCode());
        assertEquals(404, envoyer("/api/geo/zones/999999999/collines", "GET", null, null).statusCode());
        assertEquals(404, envoyer("/api/geo/collines?zoneId=999999999", "GET", null, null).statusCode());

        List<Map<String, Object>> localisations = lireListe(
                envoyer("/api/geo/localisations?communeId=" + communeC1, "GET", null, null).body());
        assertTrue(localisations.stream().allMatch(l -> nombre(l, "communeId") == communeC1
                && "BI".equals(l.get("countryCode"))));
    }

    @Test
    void rechercheBornneeAuBurundiEtNiveauValide() {
        HttpResponse<String> rep = envoyer("/api/geo/search?q=Bisinde&level=COLLINE", "GET", null, null);
        assertEquals(200, rep.statusCode(), rep.body());
        List<Map<String, Object>> resultats = lireListe(rep.body());
        assertTrue(resultats.stream().anyMatch(r -> nombre(r, "id") == collineH1
                && "BI".equals(r.get("countryCode"))));
        assertTrue(resultats.stream().noneMatch(r -> nombre(r, "id") == collineH3));

        assertEquals(400, envoyer("/api/geo/search?q=bisinde&level=PAYS", "GET", null, null).statusCode());
        assertEquals(200, envoyer("/api/geo/search?q=Etrangere&level=PROVINCE", "GET", null, null).statusCode());
        List<Map<String, Object>> etrangers = lireListe(
                envoyer("/api/geo/search?q=Etrangere&level=PROVINCE", "GET", null, null).body());
        assertTrue(etrangers.stream().noneMatch(r -> nombre(r, "id") == provinceEtranger));
    }

    @Test
    void inscriptionCitoyenVerifieLaCascadeEtLePays() {
        String email = "geo.citoyen." + suffix + "@bss.test";
        Map<String, Object> basePayload = corps(
                "email", email,
                "motDePasse", MOT_DE_PASSE,
                "prenom", "Aline",
                "nom", "Burundi",
                "telephone", "+25779000009",
                "countryCode", "BI",
                "codeLangue", "FR");

        assertEquals(400, poster("/api/auth/inscription/citoyen",
                avec(basePayload, "countryCode", "FR")).statusCode());
        assertEquals(400, poster("/api/auth/inscription/citoyen",
                avec(basePayload, "provinceId", provinceEtranger, "communeId", communeEtranger)).statusCode());
        assertEquals(400, poster("/api/auth/inscription/citoyen",
                avec(basePayload, "provinceId", provinceP1, "communeId", communeC2)).statusCode());
        assertEquals(400, poster("/api/auth/inscription/citoyen",
                avec(basePayload, "communeId", communeC1, "zoneId", zoneZ1, "collineId", collineH1)).statusCode());
        assertEquals(400, poster("/api/auth/inscription/citoyen",
                avec(basePayload, "provinceId", provinceP1, "communeId", communeC1,
                        "zoneId", zoneZ3, "collineId", collineH3)).statusCode());
        assertEquals(400, poster("/api/auth/inscription/citoyen",
                avec(basePayload, "provinceId", provinceP1, "communeId", communeC1,
                        "zoneId", zoneZ1, "collineId", collineH3)).statusCode());

        HttpResponse<String> valide = poster("/api/auth/inscription/citoyen",
                avec(basePayload, "provinceId", provinceP1, "communeId", communeC1,
                        "zoneId", zoneZ1, "collineId", collineH1));
        assertEquals(201, valide.statusCode(), valide.body());
        String jeton = seConnecter(email);

        HttpResponse<String> profil = envoyer("/api/citoyens/moi", "GET", jeton, null);
        assertEquals(200, profil.statusCode(), profil.body());
        assertEquals("BI", lireMap(profil.body()).get("countryCode"));

        assertEquals(400, envoyer("/api/citoyens/moi/localisation", "PUT", jeton,
                ecrire(corps("provinceId", provinceP1, "communeId", communeC2,
                        "zoneId", zoneZ3, "collineId", collineH3, "countryCode", "BI")), "application/json").statusCode());
        assertEquals(400, envoyer("/api/citoyens/moi/localisation", "PUT", jeton,
                ecrire(corps("provinceId", provinceP1, "communeId", communeC1,
                        "zoneId", zoneZ1, "collineId", collineH1, "countryCode", "CD")), "application/json").statusCode());

        HttpResponse<String> maj = envoyer("/api/citoyens/moi/localisation", "PUT", jeton,
                ecrire(corps("provinceId", provinceP2, "communeId", communeC2,
                        "zoneId", zoneZ3, "collineId", collineH3, "countryCode", "BI")), "application/json");
        assertEquals(200, maj.statusCode(), maj.body());
        assertEquals("BI", lireMap(maj.body()).get("countryCode"));
        assertEquals(provinceP2, nombre(lireMap(maj.body()), "provinceId"));
    }

    @Test
    void migrationV40ContientLeReferentielCompletDuBurundi() throws Exception {
        String sql;
        try (InputStream entree = getClass().getResourceAsStream(
                "/db/migration/V40__referentiel_geographique_burundi.sql")) {
            assertNotNull(entree);
            sql = new String(entree.readAllBytes(), StandardCharsets.UTF_8);
        }
        assertTrue(sql.contains("CHECK (pays = 'BI')"));
        assertEquals(5, compterTuples(sql, "INSERT INTO provinces"));
        assertEquals(42, compterTuples(sql, "INSERT INTO communes"));
        assertEquals(451, compterTuples(sql, "INSERT INTO zones"));
        assertEquals(3044, compterTuples(sql, "INSERT INTO collines"));
        assertFalse(sql.contains("'CD'"));
    }

    private int compterTuples(String sql, String debut) {
        int start = sql.indexOf(debut);
        assertTrue(start >= 0, debut + " absent");
        int fin = sql.indexOf("ON CONFLICT", start);
        if (fin < 0) {
            fin = sql.length();
        }
        return sql.substring(start, fin).lines()
                .filter(ligne -> ligne.matches("^\\s+\\('.*"))
                .toList().size();
    }

    private Province creerProvince(String code, String nom, String pays) {
        Province p = new Province();
        p.setCode(code);
        p.setNom(nom);
        p.setPays(pays);
        return provinceRepository.save(p);
    }

    private Commune creerCommune(long provinceId, String code, String nom, String pays) {
        Commune c = new Commune();
        c.setProvince(provinceRepository.findById(provinceId).orElseThrow());
        c.setCode(code);
        c.setNom(nom);
        c.setPays(pays);
        return communeRepository.save(c);
    }

    private Zone creerZone(long communeId, String code, String nom, String pays) {
        Zone z = new Zone();
        z.setCommune(communeRepository.findById(communeId).orElseThrow());
        z.setCode(code);
        z.setNom(nom);
        z.setPays(pays);
        return zoneRepository.save(z);
    }

    private Colline creerColline(long zoneId, String code, String nom, String pays) {
        Colline c = new Colline();
        c.setZone(zoneRepository.findById(zoneId).orElseThrow());
        c.setCode(code);
        c.setNom(nom);
        c.setPays(pays);
        return collineRepository.save(c);
    }

    private String seConnecter(String email) {
        HttpResponse<String> rep = poster("/api/auth/connexion",
                corps("email", email, "motDePasse", MOT_DE_PASSE));
        assertEquals(200, rep.statusCode(), rep.body());
        Object jeton = lireMap(rep.body()).get("jeton");
        assertNotNull(jeton);
        return jeton.toString();
    }

    private HttpResponse<String> poster(String chemin, Map<String, Object> corps) {
        return envoyer(chemin, "POST", null, ecrire(corps), "application/json");
    }

    private HttpResponse<String> envoyer(String chemin, String methode, String jeton, String corps) {
        return envoyer(chemin, methode, jeton, corps, corps == null ? null : "application/json");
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

    private static Map<String, Object> avec(Map<String, Object> source, Object... paires) {
        Map<String, Object> copie = new LinkedHashMap<>(source);
        for (int i = 0; i < paires.length; i += 2) {
            copie.put((String) paires[i], paires[i + 1]);
        }
        return copie;
    }

    private static Map<String, Object> corps(Object... paires) {
        Map<String, Object> corps = new LinkedHashMap<>();
        for (int i = 0; i < paires.length; i += 2) {
            corps.put((String) paires[i], paires[i + 1]);
        }
        return corps;
    }

    private long nombre(Map<String, Object> map) {
        return ((Number) map.get("id")).longValue();
    }

    private long nombre(Map<String, Object> map, String cle) {
        return ((Number) map.get(cle)).longValue();
    }
}
