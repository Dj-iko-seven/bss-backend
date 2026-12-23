package bi.bss.backend.appeldoffres.service;

import bi.bss.backend.appeldoffres.dto.SoumissionRequest;
import bi.bss.backend.appeldoffres.entity.SoumissionAppelOffres;
import bi.bss.backend.appeldoffres.repository.AppelOffresRepository;
import bi.bss.backend.appeldoffres.repository.SoumissionAppelOffresRepository;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.List;

@Service @RequiredArgsConstructor @Transactional
public class SoumissionAppelOffresService {
    private final SoumissionAppelOffresRepository repository;
    private final AppelOffresRepository appels;
    private final UtilisateurRepository utilisateurs;

    public SoumissionAppelOffres deposer(Long utilisateurId, Long appelId, SoumissionRequest req) {
        var appel = appels.findById(appelId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appel d'offres introuvable"));
        if (!AppelOffresStatut.publie(appel.getStatut()) || (appel.getDateLimite() != null && appel.getDateLimite().isBefore(Instant.now())))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet appel d'offres n'accepte plus de soumissions");
        if (appel.getPubliePar().getId().equals(utilisateurId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Le createur ne peut pas soumissionner");
        if (repository.existsByAppelOffresIdAndSoumissionnaireId(appelId, utilisateurId)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Soumission deja deposee");
        var user = utilisateurs.findById(utilisateurId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
        var s = new SoumissionAppelOffres(); s.setAppelOffres(appel); s.setSoumissionnaire(user); s.setMessage(req.message());
        return repository.save(s);
    }

    @Transactional(readOnly = true)
    public List<SoumissionAppelOffres> mesSoumissions(Long utilisateurId) { return repository.findBySoumissionnaireIdOrderByDateCreationDesc(utilisateurId); }

    @Transactional(readOnly = true)
    public List<SoumissionAppelOffres> recus(Long utilisateurId, Long appelId) {
        var appel = appels.findById(appelId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appel d'offres introuvable"));
        if (!appel.getPubliePar().getId().equals(utilisateurId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces refuse");
        return repository.findByAppelOffresIdOrderByDateCreationDesc(appelId);
    }

    public SoumissionAppelOffres traiter(Long utilisateurId, Long soumissionId, String statut) {
        var s = repository.findById(soumissionId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Soumission introuvable"));
        if (!s.getAppelOffres().getPubliePar().getId().equals(utilisateurId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces refuse");
        if (!List.of("EN_EXAMEN", "ACCEPTEE", "REJETEE").contains(statut)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Statut invalide");
        s.setStatut(statut); return repository.save(s);
    }

    private static final class AppelOffresStatut {
        static boolean publie(String statut) { return "PUBLIE".equals(statut); }
    }
}
