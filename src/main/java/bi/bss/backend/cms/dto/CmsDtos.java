package bi.bss.backend.cms.dto;

import bi.bss.backend.enums.StatutCms;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public final class CmsDtos {

    private CmsDtos() {
    }

    public record PageReponse(
            Long id,
            String code,
            String titre,
            StatutCms statut,
            Instant datePublication,
            Instant dateCreation,
            Instant dateModification
    ) {
    }

    public record PageRequete(@NotBlank String code, @NotBlank String titre) {
    }

    public record SectionReponse(
            Long id,
            Long pageId,
            String code,
            String titre,
            String contenu,
            Integer ordreAffichage,
            Boolean estVisible
    ) {
    }

    public record SectionRequete(
            @NotBlank String code,
            String titre,
            String contenu,
            Integer ordreAffichage,
            Boolean estVisible
    ) {
    }

    public record CarteReponse(
            Long id,
            Long sectionId,
            String titre,
            String description,
            String lien,
            Integer ordreAffichage
    ) {
    }

    public record CarteRequete(
            @NotBlank String titre,
            String description,
            String lien,
            Integer ordreAffichage
    ) {
    }

    public record MediaReponse(Long id, Long documentId, String legende, Integer ordreAffichage) {
    }

    public record MediaRequete(
            @NotNull Long documentId,
            String legende,
            Integer ordreAffichage
    ) {
    }

    public record VersionReponse(
            Long id,
            Long pageId,
            Integer numero,
            StatutCms statut,
            Boolean estRestauree,
            Long creePar,
            Instant dateCreation
    ) {
    }

    public record SectionDetailReponse(SectionReponse section, List<CarteReponse> cartes) {
    }

    public record PageDetailReponse(PageReponse page, List<SectionDetailReponse> sections) {
    }
}
