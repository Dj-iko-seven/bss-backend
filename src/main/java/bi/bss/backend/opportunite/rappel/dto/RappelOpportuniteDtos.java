package bi.bss.backend.opportunite.rappel.dto;

import java.time.Instant;

public final class RappelOpportuniteDtos {

    private RappelOpportuniteDtos() {
    }

    public record RappelRequete(Long opportuniteId, Instant rappelLe, String note) {
    }

    public record RappelReponse(
            Long id,
            Long opportuniteId,
            String opportuniteTitre,
            Instant rappelLe,
            String note,
            Instant dateCreation
    ) {
    }
}
