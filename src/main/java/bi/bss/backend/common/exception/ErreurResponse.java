package bi.bss.backend.common.exception;

import java.time.Instant;
import java.util.Map;

public record ErreurResponse(
        Instant horodatage,
        int statut,
        String erreur,
        String message,
        String chemin,
        Map<String, String> details
) {
}
