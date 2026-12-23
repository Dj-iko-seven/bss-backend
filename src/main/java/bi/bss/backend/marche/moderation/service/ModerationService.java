package bi.bss.backend.marche.moderation.service;

import bi.bss.backend.marche.moderation.dto.DeciderModerationRequest;
import bi.bss.backend.marche.moderation.entity.DecisionModerationProduit;
import bi.bss.backend.marche.signalement.entity.SignalementProduit;

import java.util.List;
import bi.bss.backend.marche.produit.dto.response.ProduitResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ModerationService {
    List<SignalementProduit> listerSignalements(String statut);

    DecisionModerationProduit deciderSignalement(Long adminId, Long signalementId, DeciderModerationRequest req);
    Page<ProduitResponse> listerProduitsEnAttente(Pageable pageable);
    ProduitResponse deciderProduit(Long adminId, Long produitId, DeciderModerationRequest req);
}
