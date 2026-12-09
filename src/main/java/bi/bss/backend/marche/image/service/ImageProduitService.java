package bi.bss.backend.marche.image.service;

import bi.bss.backend.marche.image.dto.AjouterImageProduitRequest;
import bi.bss.backend.marche.image.dto.ImageProduitResponse;

import java.util.List;

public interface ImageProduitService {
    List<ImageProduitResponse> lister(Long utilisateurId, Long produitId);

    ImageProduitResponse ajouter(Long utilisateurId, Long produitId, AjouterImageProduitRequest req);

    void supprimer(Long utilisateurId, Long produitId, Long imageId);
}
