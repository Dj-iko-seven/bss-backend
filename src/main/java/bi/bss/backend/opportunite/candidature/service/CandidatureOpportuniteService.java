package bi.bss.backend.opportunite.candidature.service;

import bi.bss.backend.opportunite.candidature.dto.CreerCandidatureRequest;
import bi.bss.backend.opportunite.candidature.entity.CandidatureOpportunite;

import java.util.List;

public interface CandidatureOpportuniteService {
    CandidatureOpportunite postuler(Long utilisateurId, CreerCandidatureRequest req);

    List<CandidatureOpportunite> mesCandidatures(Long utilisateurId);

    List<CandidatureOpportunite> candidaturesRecues(Long utilisateurId);

    CandidatureOpportunite changerStatut(Long utilisateurId, Long candidatureId, String statut);
}
