package bi.bss.backend.marche.image.dto;

public record ImageProduitResponse(
        Long id,
        Long documentId,
        Integer ordre,
        Boolean principale
) {
}
