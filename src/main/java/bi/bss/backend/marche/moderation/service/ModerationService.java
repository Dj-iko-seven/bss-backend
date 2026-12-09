package bi.bss.backend.marche.moderation.service;

import bi.bss.backend.marche.moderation.dto.DeciderModerationRequest;
import bi.bss.backend.marche.moderation.entity.DecisionModerationProduit;
import bi.bss.backend.marche.signalement.entity.SignalementProduit;

import java.util.List;

public interface ModerationService {
    List<SignalementProduit> listerSignalements(String statut);

    DecisionModerationProduit deciderSignalement(Long adminId, Long signalementId, DeciderModerationRequest req);
}
