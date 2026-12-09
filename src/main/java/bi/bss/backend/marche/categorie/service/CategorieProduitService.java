package bi.bss.backend.marche.categorie.service;

import bi.bss.backend.marche.categorie.dto.request.CreerCategorieProduitRequest;
import bi.bss.backend.marche.categorie.dto.response.CategorieProduitResponse;

import java.util.List;

public interface CategorieProduitService {
    List<CategorieProduitResponse> listerActives();

    CategorieProduitResponse creer(CreerCategorieProduitRequest req);
}
