package bi.bss.backend.opportunite.rappel.service;

import bi.bss.backend.opportunite.publication.entity.Opportunite;
import bi.bss.backend.opportunite.publication.repository.OpportuniteRepository;
import bi.bss.backend.opportunite.rappel.dto.RappelOpportuniteDtos;
import bi.bss.backend.opportunite.rappel.entity.RappelOpportunite;
import bi.bss.backend.opportunite.rappel.repository.RappelOpportuniteRepository;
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
public class RappelOpportuniteServiceImpl implements RappelOpportuniteService {

    private final RappelOpportuniteRepository rappelRepository;
    private final OpportuniteRepository opportuniteRepository;
    private final UtilisateurRepository utilisateurRepository;

    @Override
    @Transactional(readOnly = true)
    public List<RappelOpportuniteDtos.RappelReponse> mesRappels(Long utilisateurId) {
        return rappelRepository.findByUtilisateurId(utilisateurId).stream()
                .map(this::toReponse)
                .toList();
    }

    @Override
    public RappelOpportuniteDtos.RappelReponse creerOuMettreAJour(Long utilisateurId, RappelOpportuniteDtos.RappelRequete requete) {
        Utilisateur u = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
        Opportunite o = opportuniteRepository.findById(requete.opportuniteId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Opportunite introuvable"));
        RappelOpportunite r = rappelRepository.findByUtilisateurIdAndOpportuniteId(utilisateurId, o.getId())
                .orElseGet(() -> {
                    RappelOpportunite nouveau = new RappelOpportunite();
                    nouveau.setUtilisateur(u);
                    nouveau.setOpportunite(o);
                    return nouveau;
                });
        r.setRappelLe(requete.rappelLe());
        r.setNote(requete.note());
        return toReponse(rappelRepository.save(r));
    }

    @Override
    public void supprimer(Long utilisateurId, Long opportuniteId) {
        RappelOpportunite r = rappelRepository.findByUtilisateurIdAndOpportuniteId(utilisateurId, opportuniteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rappel introuvable"));
        rappelRepository.delete(r);
    }

    private RappelOpportuniteDtos.RappelReponse toReponse(RappelOpportunite r) {
        return new RappelOpportuniteDtos.RappelReponse(
                r.getId(),
                r.getOpportunite().getId(),
                r.getOpportunite().getTitre(),
                r.getRappelLe(),
                r.getNote(),
                r.getDateCreation()
        );
    }
}
