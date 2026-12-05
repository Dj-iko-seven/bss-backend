package bi.bss.backend.common.util;

import jakarta.servlet.http.HttpServletRequest;

public final class RequeteUtils {

    private RequeteUtils() {
    }

    public static String adresseIp(HttpServletRequest requete) {
        if (requete == null) {
            return null;
        }
        String transmise = requete.getHeader("X-Forwarded-For");
        if (transmise != null && !transmise.isBlank()) {
            return transmise.split(",")[0].trim();
        }
        String reelle = requete.getHeader("X-Real-IP");
        if (reelle != null && !reelle.isBlank()) {
            return reelle.trim();
        }
        return requete.getRemoteAddr();
    }

    public static String appareil(HttpServletRequest requete) {
        if (requete == null) {
            return null;
        }
        String agent = requete.getHeader("User-Agent");
        if (agent == null) {
            return null;
        }
        return agent.length() > 255 ? agent.substring(0, 255) : agent;
    }
}
