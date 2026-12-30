package bi.bss.backend.securite.security;

import bi.bss.backend.common.util.HachageUtils;
import bi.bss.backend.common.util.RoleNormalisation;
import bi.bss.backend.securite.service.SessionService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String ATTRIBUT_JTI = "bss.jti";
    public static final String ATTRIBUT_ROLES = "bss.roles";

    private final JwtService jwtService;
    private final UtilisateurDetailsService utilisateurDetailsService;
    private final SessionService sessionService;

    public JwtAuthenticationFilter(JwtService jwtService,
                                   UtilisateurDetailsService utilisateurDetailsService,
                                   SessionService sessionService) {
        this.jwtService = jwtService;
        this.utilisateurDetailsService = utilisateurDetailsService;
        this.sessionService = sessionService;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest requete,
                                    @NonNull HttpServletResponse reponse,
                                    @NonNull FilterChain chaine) throws ServletException, IOException {
        String enTete = requete.getHeader("Authorization");
        if (enTete != null && enTete.startsWith("Bearer ")
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            String jeton = enTete.substring(7).trim();
            try {
                Claims claims = jwtService.analyser(jeton);
                String jti = claims.getId();
                if (jti != null && sessionService.estActive(HachageUtils.sha256Hex(jti))) {
                    Long utilisateurId = Long.valueOf(claims.getSubject());
                    UserDetails principal = utilisateurDetailsService.loadUserById(utilisateurId);
                    if (principal.isEnabled()) {
                        UsernamePasswordAuthenticationToken authentification =
                                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
                        authentification.setDetails(new WebAuthenticationDetailsSource().buildDetails(requete));
                        SecurityContextHolder.getContext().setAuthentication(authentification);
                        requete.setAttribute(ATTRIBUT_JTI, jti);
                        Object rolesJeton = claims.get("roles");
                        if (rolesJeton instanceof Collection<?> collection) {
                            requete.setAttribute(ATTRIBUT_ROLES, RoleNormalisation.normaliserRoles(collection));
                        }
                    }
                }
            } catch (Exception ignore) {
                SecurityContextHolder.clearContext();
            }
        }
        chaine.doFilter(requete, reponse);
    }
}
