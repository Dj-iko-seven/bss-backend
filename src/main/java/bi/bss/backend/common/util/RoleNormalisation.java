package bi.bss.backend.common.util;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

public final class RoleNormalisation {

    public static final String SUPER_ADMIN = "SUPER_ADMIN";
    public static final String ROLE_SUPER_ADMIN = "ROLE_SUPER_ADMIN";

    private static final String ALIAS_SUPER_ADMIN = "SUPER_ADMINISTRATEUR";
    private static final String ROLE_ALIAS_SUPER_ADMIN = "ROLE_SUPER_ADMINISTRATEUR";
    private static final String PREFIXE_ROLE = "ROLE_";

    private RoleNormalisation() {
    }

    public static String normaliserCode(String code) {
        if (code == null) {
            return null;
        }
        String nettoye = code.trim().toUpperCase(Locale.ROOT);
        if (ALIAS_SUPER_ADMIN.equals(nettoye) || ROLE_ALIAS_SUPER_ADMIN.equals(nettoye)) {
            return SUPER_ADMIN;
        }
        return nettoye.startsWith(PREFIXE_ROLE) ? nettoye.substring(PREFIXE_ROLE.length()) : nettoye;
    }

    public static String normaliserAutorite(String autorite) {
        if (autorite == null) {
            return null;
        }
        String nettoye = autorite.trim().toUpperCase(Locale.ROOT);
        if (ALIAS_SUPER_ADMIN.equals(nettoye) || ROLE_ALIAS_SUPER_ADMIN.equals(nettoye)) {
            return ROLE_SUPER_ADMIN;
        }
        return nettoye;
    }

    public static Set<String> normaliserRoles(Collection<?> codes) {
        Set<String> resultat = new LinkedHashSet<>();
        if (codes == null) {
            return resultat;
        }
        for (Object objet : codes) {
            if (objet == null) {
                continue;
            }
            String normalise = normaliserCode(objet.toString());
            if (normalise != null && !normalise.isBlank()) {
                resultat.add(normalise);
            }
        }
        return resultat;
    }

    public static Set<GrantedAuthority> normaliserAutorites(Collection<? extends GrantedAuthority> autorites) {
        Set<GrantedAuthority> resultat = new LinkedHashSet<>();
        if (autorites == null) {
            return resultat;
        }
        for (GrantedAuthority autorite : autorites) {
            if (autorite == null) {
                continue;
            }
            String normalisee = normaliserAutorite(autorite.getAuthority());
            if (normalisee != null && !normalisee.isBlank()) {
                resultat.add(new SimpleGrantedAuthority(normalisee));
            }
        }
        return resultat;
    }
}
