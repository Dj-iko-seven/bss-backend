package bi.bss.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerMethod;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME = "bearerAuth";

    private static final Map<String, String> MODULES = Map.ofEntries(
            Map.entry("abonnement", "Abonnements"),
            Map.entry("administrateur", "Agents publics"),
            Map.entry("appeldoffres", "Appels d'offres"),
            Map.entry("assistance", "Assistance"),
            Map.entry("audit", "Audit"),
            Map.entry("cms", "CMS"),
            Map.entry("document", "Documents"),
            Map.entry("entreprise", "Entreprises"),
            Map.entry("geographie", "Géographie"),
            Map.entry("geolocalisation", "Géolocalisation"),
            Map.entry("institution", "Institutions"),
            Map.entry("langue", "Langues"),
            Map.entry("marche", "Marché BSS"),
            Map.entry("notification", "Notifications"),
            Map.entry("opportunite", "Opportunités"),
            Map.entry("paiement", "Paiements"),
            Map.entry("profil", "Profils"),
            Map.entry("profilprofessionnel", "Profils professionnels"),
            Map.entry("recommandation", "Recommandations"),
            Map.entry("securite", "Authentification et sécurité"),
            Map.entry("service", "Services publics"),
            Map.entry("statistique", "Statistiques"),
            Map.entry("verificationentreprise", "Vérification entreprises")
    );

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Backend - Burundi Smart Service (BSS)")
                        .version("1.0.0")
                        .description("Documentation interactive des services REST, incluant la gestion des paiements Mobile Money (Lumicash / Ecocash).")
                        .contact(new Contact().name("BSS Backend")))
                .addServersItem(new Server().url("/"))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME,
                                new SecurityScheme()
                                        .name(SECURITY_SCHEME)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }

    @Bean
    public OperationCustomizer documentationAutomatique() {
        return (operation, handlerMethod) -> {
            List<String> tags = operation.getTags();
            String tagParDefaut = handlerMethod.getBeanType().getSimpleName()
                    .replaceAll("([a-z0-9])([A-Z])", "$1-$2")
                    .toLowerCase(Locale.ROOT);
            if (tags == null || tags.isEmpty()
                    || (tags.size() == 1 && tags.get(0).equalsIgnoreCase(tagParDefaut))) {
                operation.setTags(List.of(moduleDe(handlerMethod)));
            }
            if (operation.getSummary() == null || operation.getSummary().isBlank()) {
                operation.setSummary(libelleDe(handlerMethod.getMethod().getName()));
            }
            return operation;
        };
    }

    private String moduleDe(HandlerMethod handlerMethod) {
        String packageName = handlerMethod.getBeanType().getPackageName();
        String segment = packageName.startsWith("bi.bss.backend.")
                ? packageName.substring("bi.bss.backend.".length()).split("\\.")[0]
                : "general";
        return MODULES.getOrDefault(segment, segment.substring(0, 1).toUpperCase(Locale.ROOT) + segment.substring(1));
    }

    private String libelleDe(String nomMethode) {
        String libelle = nomMethode.replaceAll("([a-z])([A-Z])", "$1 $2")
                .replaceAll("([A-Z])([A-Z][a-z])", "$1 $2")
                .replace('_', ' ')
                .trim();
        return libelle.substring(0, 1).toUpperCase(Locale.ROOT) + libelle.substring(1);
    }
}
