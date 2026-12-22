package bi.bss.backend.appeldoffres.service;

import bi.bss.backend.appeldoffres.dto.AppelOffresResponse;
import bi.bss.backend.appeldoffres.dto.CreerAppelOffresRequest;
import bi.bss.backend.appeldoffres.entity.AppelOffres;
import bi.bss.backend.appeldoffres.repository.AppelOffresRepository;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Transactional
public class AppelOffresServiceImpl implements AppelOffresService {

    private final AppelOffresRepository repository;
    private final UtilisateurRepository utilisateurRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<AppelOffresResponse> listerPublies(Pageable pageable) {
        return repository.findByStatutAndEstSupprimeLogiqueFalse(AppelOffres.StatutAppelOffres.PUBLIE.name(), pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AppelOffresResponse obtenir(Long id) {
        AppelOffres a = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appel d'offres introuvable"));
        if (Boolean.TRUE.equals(a.getEstSupprimeLogique())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Appel d'offres introuvable");
        }
        return toResponse(a);
    }

    @Override
    public AppelOffresResponse creer(Long utilisateurId, CreerAppelOffresRequest req) {
        Utilisateur u = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
        // Regle: entreprise ne peut pas publier un appel d'offres public officiel (simplifie: tout appel cree ici est prive/non officiel sauf workflow institution)
        AppelOffres a = new AppelOffres();
        a.setPubliePar(u);
        a.setEstOfficielPublic(false);
        a.setTitre(req.titre());
        a.setDescription(req.description());
        a.setOrganismeNom(req.organismeNom());
        a.setLocalisationTextuelle(req.localisationTextuelle());
        a.setDateLimite(req.dateLimite());
        a.setStatut(AppelOffres.StatutAppelOffres.BROUILLON.name());
        return toResponse(repository.save(a));
    }

    @Override
    public AppelOffresResponse publier(Long utilisateurId, Long id) {
        AppelOffres a = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appel d'offres introuvable"));
        if (!a.getPubliePar().getId().equals(utilisateurId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces refuse");
        }
        // Interdire de rendre officiel public depuis ce flux
        a.setEstOfficielPublic(false);
        a.setStatut(AppelOffres.StatutAppelOffres.PUBLIE.name());
        a.setDatePublication(Instant.now());
        return toResponse(repository.save(a));
    }

    private AppelOffresResponse toResponse(AppelOffres a) {
        return new AppelOffresResponse(
                a.getId(),
                a.getReferencePublique(),
                a.getTitre(),
                a.getDescription(),
                a.getOrganismeNom(),
                a.getLocalisationTextuelle(),
                a.getEstOfficielPublic(),
                a.getStatut(),
                a.getDatePublication(),
                a.getDateLimite()
        );
    }
}
