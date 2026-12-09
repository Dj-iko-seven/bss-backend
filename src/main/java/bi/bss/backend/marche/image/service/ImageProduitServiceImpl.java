package bi.bss.backend.marche.image.service;

import bi.bss.backend.document.entity.Document;
import bi.bss.backend.document.repository.DocumentRepository;
import bi.bss.backend.marche.image.dto.AjouterImageProduitRequest;
import bi.bss.backend.marche.image.dto.ImageProduitResponse;
import bi.bss.backend.marche.image.entity.ImageProduit;
import bi.bss.backend.marche.image.repository.ImageProduitRepository;
import bi.bss.backend.marche.produit.entity.Produit;
import bi.bss.backend.marche.produit.repository.ProduitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ImageProduitServiceImpl implements ImageProduitService {

    private final ImageProduitRepository imageRepo;
    private final ProduitRepository produitRepo;
    private final DocumentRepository documentRepo;

    @Override
    @Transactional(readOnly = true)
    public List<ImageProduitResponse> lister(Long utilisateurId, Long produitId) {
        Produit p = requireOwned(utilisateurId, produitId);
        return imageRepo.findByProduitIdOrderByOrdreAsc(p.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ImageProduitResponse ajouter(Long utilisateurId, Long produitId, AjouterImageProduitRequest req) {
        Produit p = requireOwned(utilisateurId, produitId);
        Document d = documentRepo.findById(req.documentId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Document introuvable"));
        ImageProduit img = new ImageProduit();
        img.setProduit(p);
        img.setDocument(d);
        img.setOrdre(req.ordre() != null ? req.ordre() : 0);
        img.setPrincipale(Boolean.TRUE.equals(req.principale()));
        return toResponse(imageRepo.save(img));
    }

    @Override
    public void supprimer(Long utilisateurId, Long produitId, Long imageId) {
        Produit p = requireOwned(utilisateurId, produitId);
        ImageProduit img = imageRepo.findById(imageId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image introuvable"));
        if (!img.getProduit().getId().equals(p.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces refuse");
        }
        imageRepo.delete(img);
    }

    private Produit requireOwned(Long utilisateurId, Long produitId) {
        Produit p = produitRepo.findById(produitId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
        if (!p.getVendeurUtilisateur().getId().equals(utilisateurId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces refuse");
        }
        return p;
    }

    private ImageProduitResponse toResponse(ImageProduit img) {
        return new ImageProduitResponse(img.getId(), img.getDocument().getId(), img.getOrdre(), img.getPrincipale());
    }
}
