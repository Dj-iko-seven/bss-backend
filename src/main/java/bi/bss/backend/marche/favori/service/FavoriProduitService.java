package bi.bss.backend.marche.favori.service;

import bi.bss.backend.marche.favori.entity.FavoriProduit;

import java.util.List;

public interface FavoriProduitService {
    List<FavoriProduit> lister(Long utilisateurId);

    void ajouter(Long utilisateurId, Long produitId);

    void retirer(Long utilisateurId, Long produitId);
}
