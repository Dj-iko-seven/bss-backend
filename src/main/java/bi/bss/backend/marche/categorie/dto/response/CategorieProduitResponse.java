package bi.bss.backend.marche.categorie.dto.response;

public record CategorieProduitResponse(
        Long id,
        String code,
        String libelle,
        String description,
        Long parentId,
        Boolean actif
) {
}
