package bi.bss.backend.recommandation.service;

import bi.bss.backend.recommandation.entity.Recommandation;

import java.util.List;

public interface RecommandationService {
    List<Recommandation> pourMoi(Long utilisateurId);
}
