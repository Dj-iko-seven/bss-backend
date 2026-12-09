package bi.bss.backend.marche.signalement.service;

import bi.bss.backend.marche.produit.entity.Produit;
import bi.bss.backend.marche.produit.repository.ProduitRepository;
import bi.bss.backend.marche.signalement.dto.CreerSignalementRequest;
import bi.bss.backend.marche.signalement.entity.SignalementProduit;
import bi.bss.backend.marche.signalement.repository.SignalementProduitRepository;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional
public class SignalementServiceImpl implements SignalementService {

    private final SignalementProduitRepository signalementRepository;
    private final ProduitRepository produitRepository;
    private final UtilisateurRepository utilisateurRepository;

    @Override
    public SignalementProduit creer(Long utilisateurId, Long produitId, CreerSignalementRequest req) {
        Utilisateur u = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
        Produit p = produitRepository.findById(produitId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
        SignalementProduit s = new SignalementProduit();
        s.setProduit(p);
        s.setSignalePar(u);
        s.setMotif(req.motif());
        s.setDescription(req.description());
        s.setStatut(SignalementProduit.StatutSignalement.OUVERT.name());
        return signalementRepository.save(s);
    }
}
