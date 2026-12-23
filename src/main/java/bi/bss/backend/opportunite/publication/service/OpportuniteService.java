package bi.bss.backend.opportunite.publication.service;

import bi.bss.backend.opportunite.publication.dto.CreerOpportuniteRequest;
import bi.bss.backend.opportunite.publication.dto.OpportuniteResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OpportuniteService {
    Page<OpportuniteResponse> listerPubliees(Pageable pageable);

    OpportuniteResponse obtenir(Long id);

    OpportuniteResponse creer(Long utilisateurId, CreerOpportuniteRequest req);

    OpportuniteResponse publier(Long utilisateurId, Long id);
    Page<OpportuniteResponse> mesOpportunites(Long utilisateurId, Pageable pageable);
    OpportuniteResponse modifier(Long utilisateurId, Long id, CreerOpportuniteRequest req);
    void supprimer(Long utilisateurId, Long id);
}
