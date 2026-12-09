package bi.bss.backend.marche.signalement.service;

import bi.bss.backend.marche.signalement.dto.CreerSignalementRequest;
import bi.bss.backend.marche.signalement.entity.SignalementProduit;

public interface SignalementService {
    SignalementProduit creer(Long utilisateurId, Long produitId, CreerSignalementRequest req);
}
