package bi.bss.backend.marche.favori.service;

import bi.bss.backend.marche.favori.entity.FavoriProduit;
import bi.bss.backend.marche.favori.repository.FavoriProduitRepository;
import bi.bss.backend.marche.produit.entity.Produit;
import bi.bss.backend.marche.produit.repository.ProduitRepository;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class FavoriProduitServiceImpl implements FavoriProduitService {

    private final FavoriProduitRepository favoriRepo;
    private final ProduitRepository produitRepo;
    private final UtilisateurRepository utilisateurRepo;

    @Override
    @Transactional(readOnly = true)
    public List<FavoriProduit> lister(Long utilisateurId) {
        return favoriRepo.findByUtilisateurId(utilisateurId);
    }

    @Override
    public void ajouter(Long utilisateurId, Long produitId) {
        if (favoriRepo.existsByUtilisateurIdAndProduitId(utilisateurId, produitId)) {
            return;
        }
        Utilisateur u = utilisateurRepo.findById(utilisateurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
        Produit p = produitRepo.findById(produitId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
        FavoriProduit f = new FavoriProduit();
        f.setUtilisateur(u);
        f.setProduit(p);
        favoriRepo.save(f);
    }

    @Override
    public void retirer(Long utilisateurId, Long produitId) {
        FavoriProduit f = favoriRepo.findByUtilisateurIdAndProduitId(utilisateurId, produitId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Favori introuvable"));
        favoriRepo.delete(f);
    }
}
