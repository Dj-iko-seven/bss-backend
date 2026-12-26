package bi.bss.backend.opportunite.candidature.repository;

import bi.bss.backend.opportunite.candidature.entity.CandidatureOpportunite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidatureOpportuniteRepository extends JpaRepository<CandidatureOpportunite, Long> {
    List<CandidatureOpportunite> findByCandidatId(Long candidatId);

    List<CandidatureOpportunite> findByOpportunitePublieParId(Long utilisateurId);

    List<CandidatureOpportunite> findByOpportuniteId(Long opportuniteId);

    boolean existsByOpportuniteIdAndCandidatId(Long opportuniteId, Long candidatId);
}
