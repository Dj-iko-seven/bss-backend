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

    @Override
    @Transactional(readOnly = true)
    public List<CandidatureOpportunite> candidaturesRecues(Long utilisateurId) {
        return candidatureRepo.findByOpportunitePublieParId(utilisateurId);
    }

    @Override
    public CandidatureOpportunite changerStatut(Long utilisateurId, Long candidatureId, String statut) {
        if (statut == null || statut.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Statut requis");
        }
        String nouveau = statut.trim().toUpperCase();
        if (!java.util.Set.of("SOUMISE", "EN_COURS", "ACCEPTEE", "REFUSEE", "RETIREE").contains(nouveau)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Statut invalide");
        }
        CandidatureOpportunite c = candidatureRepo.findById(candidatureId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidature introuvable"));
        boolean candidat = c.getCandidat().getId().equals(utilisateurId);
        boolean publieur = c.getOpportunite().getPubliePar().getId().equals(utilisateurId);
        if ("RETIREE".equals(nouveau)) {
            if (!candidat) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces refuse");
            }
        } else if (!publieur) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces refuse");
        }
        c.setStatut(nouveau);
        return candidatureRepo.save(c);
    }
}
