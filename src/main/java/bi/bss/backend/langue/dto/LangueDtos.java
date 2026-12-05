package bi.bss.backend.langue.dto;

import jakarta.validation.constraints.NotBlank;

public final class LangueDtos {

    private LangueDtos() {
    }

    public record LangueReponse(Long id, String code, String libelle, Boolean estDefaut) {
    }

    public record LangueRequete(
            @NotBlank String code,
            @NotBlank String libelle,
            Boolean estDefaut
    ) {
    }

    public record TraductionReponse(Long id, String cle, String langueCode, String texte, String contexte) {
    }

    public record TraductionRequete(
            @NotBlank String cle,
            @NotBlank String langueCode,
            @NotBlank String texte,
            String contexte
    ) {
    }

    public record PreferenceLangueReponse(String langueCode, String libelle) {
    }

    public record PreferenceLangueRequete(@NotBlank String codeLangue) {
    }
}
