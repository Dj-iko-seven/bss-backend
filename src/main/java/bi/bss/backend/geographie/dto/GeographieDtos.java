package bi.bss.backend.geographie.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public final class GeographieDtos {

    private GeographieDtos() {
    }

    public record ProvinceReponse(Long id, String code, String nom) {
    }

    public record CommuneReponse(Long id, Long provinceId, String code, String nom) {
    }

    public record ZoneReponse(Long id, Long communeId, String code, String nom) {
    }

    public record CollineReponse(Long id, Long zoneId, String code, String nom) {
    }

    public record LocalisationReponse(Long id, Long provinceId, Long communeId, Long zoneId, Long collineId,
                                      String adresse, String complementAdresse, BigDecimal latitude,
                                      BigDecimal longitude) {
    }

    public record ProvinceRequete(@NotBlank String code, @NotBlank String nom) {
    }

    public record CommuneRequete(@NotNull Long provinceId, @NotBlank String code, @NotBlank String nom) {
    }

    public record ZoneRequete(@NotNull Long communeId, @NotBlank String code, @NotBlank String nom) {
    }

    public record CollineRequete(@NotNull Long zoneId, @NotBlank String code, @NotBlank String nom) {
    }

    public record LocalisationRequete(@NotNull Long provinceId, @NotNull Long communeId, Long zoneId,
                                      Long collineId, String adresse, String complementAdresse,
                                      BigDecimal latitude, BigDecimal longitude) {
    }
}
