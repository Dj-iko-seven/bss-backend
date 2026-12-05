package bi.bss.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bss.jwt")
public record JwtProperties(String secret, long expirationMinutes) {
}
