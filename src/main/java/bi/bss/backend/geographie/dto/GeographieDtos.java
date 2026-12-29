package bi.bss.backend.geographie.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public final class GeographieDtos {

    public static final String PAYS_BURUNDI = "BI";
    private static final String MESSAGE_PAYS = "Seul le Burundi (BI) est autorise";

    private GeographieDtos() {
    }

    public enum NiveauRecherche {
        PROVINCE, COMMUNE, ZONE, COLLINE
    }

    public record ProvinceReponse(Long id, String code, String nom, String countryCode) {
    }

    public record CommuneReponse(Long id, Long provinceId, String code, String nom, String countryCode) {
    }

    public record ZoneReponse(Long id, Long communeId, String code, String nom, String countryCode) {
    }

    public record CollineReponse(Long id, Long zoneId, String code, String nom, String countryCode) {
    }

    public record LocalisationReponse(Long id, Long provinceId, Long communeId, Long zoneId, Long collineId,
                                      String adresse, String complementAdresse, BigDecimal latitude,
                                      BigDecimal longitude, String countryCode) {
    }

    public record RechercheReponse(NiveauRecherche level, Long id, String code, String nom, String countryCode,
                                   Long provinceId, Long communeId, Long zoneId, Long collineId) {
    }

    public record ProvinceRequete(@NotBlank String code, @NotBlank String nom,
                                  @Pattern(regexp = "BI", message = MESSAGE_PAYS) String countryCode) {
    }

    public record CommuneRequete(@NotNull Long provinceId, @NotBlank String code, @NotBlank String nom,
                                 @Pattern(regexp = "BI", message = MESSAGE_PAYS) String countryCode) {
    }

    public record ZoneRequete(@NotNull Long communeId, @NotBlank String code, @NotBlank String nom,
                              @Pattern(regexp = "BI", message = MESSAGE_PAYS) String countryCode) {
    }

    public record CollineRequete(@NotNull Long zoneId, @NotBlank String code, @NotBlank String nom,
                                 @Pattern(regexp = "BI", message = MESSAGE_PAYS) String countryCode) {
    }

    public record LocalisationRequete(@NotNull Long provinceId, @NotNull Long communeId, Long zoneId,
                                      Long collineId, String adresse, String complementAdresse,
                                      BigDecimal latitude, BigDecimal longitude,
                                      @Pattern(regexp = "BI", message = MESSAGE_PAYS) String countryCode) {
    }
}
