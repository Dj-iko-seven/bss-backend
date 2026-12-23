package bi.bss.backend.marche.produit.service;

import bi.bss.backend.marche.produit.dto.request.CreerProduitRequest;
import bi.bss.backend.marche.produit.dto.request.MettreAJourProduitRequest;
import bi.bss.backend.marche.produit.dto.response.ProduitResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ProduitService {
    Page<ProduitResponse> listerPublies(Pageable pageable);

    Page<ProduitResponse> mesProduits(Long utilisateurId, Pageable pageable);

    ProduitResponse obtenirParReference(UUID reference);

    ProduitResponse obtenirParId(Long id);

    ProduitResponse creer(Long utilisateurId, CreerProduitRequest req);

    ProduitResponse mettreAJour(Long utilisateurId, Long produitId, MettreAJourProduitRequest req);

    ProduitResponse publier(Long utilisateurId, Long produitId);

    void supprimerLogiquement(Long utilisateurId, Long produitId);

    ProduitResponse modifierDisponibilite(Long utilisateurId, Long produitId, boolean disponible);
}
