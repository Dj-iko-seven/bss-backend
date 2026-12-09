package bi.bss.backend.recommandation.service;

import bi.bss.backend.opportunite.publication.entity.Opportunite;
import bi.bss.backend.opportunite.publication.repository.OpportuniteRepository;
import bi.bss.backend.recommandation.entity.Recommandation;
import bi.bss.backend.recommandation.repository.RecommandationRepository;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RecommandationServiceImpl implements RecommandationService {

    private final RecommandationRepository recommandationRepository;
    private final OpportuniteRepository opportuniteRepository;
    private final UtilisateurRepository utilisateurRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Recommandation> pourMoi(Long utilisateurId) {
        List<Recommandation> existing = recommandationRepository.findByUtilisateurIdOrderByScoreDesc(utilisateurId);
        if (!existing.isEmpty()) {
            return existing;
        }
        // v1 simple: recommander les dernieres opportunites publiees (score indicatif)
        Utilisateur u = utilisateurRepository.findById(utilisateurId).orElseThrow();
        List<Opportunite> ops = opportuniteRepository.findByStatutAndEstSupprimeLogiqueFalse(Opportunite.StatutOpportunite.PUBLIEE.name(),
                org.springframework.data.domain.PageRequest.of(0, 10)).getContent();
        return ops.stream().map(o -> {
            Recommandation r = new Recommandation();
            r.setUtilisateur(u);
            r.setOpportunite(o);
            r.setScore(new BigDecimal("50.00"));
            r.setExplication("Recommendation initiale (v1) basee sur les opportunites publiees recentes.");
            return recommandationRepository.save(r);
        }).toList();
    }
}
