package bi.bss.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class OpenApiExportTest {

    @LocalServerPort
    private int port;

    @Test
    void exporterLaSpecificationOpenApi() throws Exception {
        HttpResponse<String> reponse = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/v3/api-docs"))
                        .header("Accept", "application/json")
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        assertEquals(200, reponse.statusCode(), reponse.body());
        String json = reponse.body();

        if (Boolean.getBoolean("generateOpenApi")) {
            Files.writeString(Path.of("bss-openapi.json"), json + "\n", StandardCharsets.UTF_8);
        }

        assertTrue(json.contains("\"/api/geo/provinces\""));
        assertTrue(json.contains("\"/api/geo/search\""));
        assertTrue(json.contains("\"countryCode\""));
        assertTrue(json.contains("\"level\"") && json.contains("PROVINCE"));
    }
}
