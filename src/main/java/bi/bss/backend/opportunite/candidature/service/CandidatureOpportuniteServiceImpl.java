package bi.bss.backend.opportunite.candidature.service;

import bi.bss.backend.opportunite.candidature.dto.CreerCandidatureRequest;
import bi.bss.backend.opportunite.candidature.entity.CandidatureOpportunite;
import bi.bss.backend.opportunite.candidature.repository.CandidatureOpportuniteRepository;
import bi.bss.backend.opportunite.publication.entity.Opportunite;
import bi.bss.backend.opportunite.publication.repository.OpportuniteRepository;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CandidatureOpportuniteServiceImpl implements CandidatureOpportuniteService {

    private final CandidatureOpportuniteRepository candidatureRepo;
    private final OpportuniteRepository opportuniteRepo;
    private final UtilisateurRepository utilisateurRepo;

    @Override
    public CandidatureOpportunite postuler(Long utilisateurId, CreerCandidatureRequest req) {
        if (candidatureRepo.existsByOpportuniteIdAndCandidatId(req.opportuniteId(), utilisateurId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Candidature deja existante");
        }
        Utilisateur u = utilisateurRepo.findById(utilisateurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
        Opportunite o = opportuniteRepo.findById(req.opportuniteId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Opportunite introuvable"));
        CandidatureOpportunite c = new CandidatureOpportunite();
        c.setOpportunite(o);
        c.setCandidat(u);
        c.setMessage(req.message());
        c.setStatut("SOUMISE");
        return candidatureRepo.save(c);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CandidatureOpportunite> mesCandidatures(Long utilisateurId) {
        return candidatureRepo.findByCandidatId(utilisateurId);
    }
}
