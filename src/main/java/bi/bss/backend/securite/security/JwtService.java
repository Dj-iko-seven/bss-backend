package bi.bss.backend.securite.security;

import bi.bss.backend.common.util.HachageUtils;
import bi.bss.backend.config.JwtProperties;
import bi.bss.backend.securite.entity.Utilisateur;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey cle;
    private final long dureeMinutes;

    public JwtService(JwtProperties proprietes) {
        this.cle = Keys.hmacShaKeyFor(proprietes.secret().getBytes(StandardCharsets.UTF_8));
        this.dureeMinutes = proprietes.expirationMinutes() > 0 ? proprietes.expirationMinutes() : 60L;
    }

    public JetonGenere generer(Utilisateur utilisateur, Collection<String> roles, Collection<String> permissions) {
        String jti = UUID.randomUUID().toString();
        Instant maintenant = Instant.now();
        Instant expiration = maintenant.plus(dureeMinutes, ChronoUnit.MINUTES);
        String jeton = Jwts.builder()
                .subject(String.valueOf(utilisateur.getId()))
                .id(jti)
                .claim("email", utilisateur.getAdresseEmail())
                .claim("roles", roles)
                .claim("permissions", permissions)
                .issuedAt(Date.from(maintenant))
                .expiration(Date.from(expiration))
                .signWith(cle)
                .compact();
        return new JetonGenere(jeton, jti, HachageUtils.sha256Hex(jti), expiration);
    }

    public Claims analyser(String jeton) {
        return Jwts.parser()
                .verifyWith(cle)
                .build()
                .parseSignedClaims(jeton)
                .getPayload();
    }

    public Long extraireUtilisateurId(String jeton) {
        return Long.valueOf(analyser(jeton).getSubject());
    }

    public String extraireJti(String jeton) {
        return analyser(jeton).getId();
    }

    public long getDureeMinutes() {
        return dureeMinutes;
    }

    public record JetonGenere(String jeton, String jti, String jtiHash, Instant expiration) {
    }
}
