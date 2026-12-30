package bi.bss.backend.securite.security;

import bi.bss.backend.common.exception.AccesRefuseException;
import bi.bss.backend.common.util.RoleNormalisation;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecuriteUtils {

    private SecuriteUtils() {
    }

    public static UtilisateurPrincipal principal() {
        Authentication authentification = SecurityContextHolder.getContext().getAuthentication();
        if (authentification == null || !(authentification.getPrincipal() instanceof UtilisateurPrincipal principal)) {
            throw new AccesRefuseException("Aucun utilisateur authentifie");
        }
        return principal;
    }

    public static Long utilisateurId() {
        return principal().getId();
    }

    public static boolean aRole(String codeRole) {
        return principal().getRoles().contains(RoleNormalisation.normaliserCode(codeRole));
    }

    public static boolean aAuthority(String authority) {
        return principal().getAuthorities().stream()
                .anyMatch(autorite -> autorite.getAuthority().equals(authority));
    }
}
