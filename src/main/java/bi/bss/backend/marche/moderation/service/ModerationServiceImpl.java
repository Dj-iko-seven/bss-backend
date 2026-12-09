package bi.bss.backend.marche.moderation.service;

import bi.bss.backend.marche.moderation.dto.DeciderModerationRequest;
import bi.bss.backend.marche.moderation.entity.DecisionModerationProduit;
import bi.bss.backend.marche.moderation.repository.DecisionModerationProduitRepository;
import bi.bss.backend.marche.produit.entity.Produit;
import bi.bss.backend.marche.produit.repository.ProduitRepository;
import bi.bss.backend.marche.signalement.entity.SignalementProduit;
import bi.bss.backend.marche.signalement.repository.SignalementProduitRepository;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ModerationServiceImpl implements ModerationService {

    private final SignalementProduitRepository signalementRepo;
    private final DecisionModerationProduitRepository decisionRepo;
    private final ProduitRepository produitRepo;
    private final UtilisateurRepository utilisateurRepo;

    @Override
    @Transactional(readOnly = true)
    public List<SignalementProduit> listerSignalements(String statut) {
        List<SignalementProduit> all = signalementRepo.findAll();
        if (statut == null || statut.isBlank()) {
            return all;
        }
        return all.stream().filter(s -> statut.equalsIgnoreCase(s.getStatut())).toList();
    }

    @Override
    public DecisionModerationProduit deciderSignalement(Long adminId, Long signalementId, DeciderModerationRequest req) {
        Utilisateur admin = utilisateurRepo.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Admin introuvable"));
        SignalementProduit sig = signalementRepo.findById(signalementId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Signalement introuvable"));
        Produit p = sig.getProduit();

        DecisionModerationProduit d = new DecisionModerationProduit();
        d.setProduit(p);
        d.setModerateur(admin);
        String action = req.action() == null ? "" : req.action().toUpperCase();
        if ("MASQUER".equals(action)) {
            d.setDecision(DecisionModerationProduit.DecisionModeration.MASQUER.name());
            p.setStatut(Produit.StatutProduit.MASQUE);
            produitRepo.save(p);
        } else if ("RETIRER".equals(action) || "SUPPRIMER".equals(action)) {
            d.setDecision(DecisionModerationProduit.DecisionModeration.SUPPRIMER_LOGIQUEMENT.name());
            p.setStatut(Produit.StatutProduit.SUPPRIME);
            p.setEstSupprimeLogique(true);
            produitRepo.save(p);
        } else {
            d.setDecision(DecisionModerationProduit.DecisionModeration.APPROUVER.name());
        }
        d.setMotif(req.commentaire());
        decisionRepo.save(d);

        sig.setStatut(SignalementProduit.StatutSignalement.TRAITE.name());
        sig.setTraitePar(admin);
        sig.setDateTraitement(Instant.now());
        signalementRepo.save(sig);

        return d;
    }
}
