package bi.bss.backend.opportunite.publication.service;

import bi.bss.backend.opportunite.categorie.entity.CategorieOpportunite;
import bi.bss.backend.opportunite.categorie.repository.CategorieOpportuniteRepository;
import bi.bss.backend.opportunite.publication.dto.CreerOpportuniteRequest;
import bi.bss.backend.opportunite.publication.dto.OpportuniteResponse;
import bi.bss.backend.opportunite.publication.entity.Opportunite;
import bi.bss.backend.opportunite.publication.repository.OpportuniteRepository;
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
public class OpportuniteServiceImpl implements OpportuniteService {

    private final OpportuniteRepository opportuniteRepository;
    private final CategorieOpportuniteRepository categorieRepository;
    private final UtilisateurRepository utilisateurRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<OpportuniteResponse> listerPubliees(Pageable pageable) {
        return opportuniteRepository.findByStatutAndEstSupprimeLogiqueFalse(Opportunite.StatutOpportunite.PUBLIEE.name(), pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public OpportuniteResponse obtenir(Long id) {
        Opportunite o = opportuniteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Opportunite introuvable"));
        if (Boolean.TRUE.equals(o.getEstSupprimeLogique())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Opportunite introuvable");
        }
        return toResponse(o);
    }

    @Override
    public OpportuniteResponse creer(Long utilisateurId, CreerOpportuniteRequest req) {
        Utilisateur u = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
        Opportunite o = new Opportunite();
        o.setPubliePar(u);
        o.setTypeOpportunite(req.typeOpportunite());
        o.setTitre(req.titre());
        o.setDescription(req.description());
        o.setOrganisationNom(req.organisationNom());
        o.setLocalisationTextuelle(req.localisationTextuelle());
        o.setDateLimite(req.dateLimite());
        if (req.categorieId() != null) {
            CategorieOpportunite c = categorieRepository.findById(req.categorieId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categorie introuvable"));
            o.setCategorie(c);
        }
        o.setStatut(Opportunite.StatutOpportunite.BROUILLON.name());
        return toResponse(opportuniteRepository.save(o));
    }

    @Override
    public OpportuniteResponse publier(Long utilisateurId, Long id) {
        Opportunite o = opportuniteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Opportunite introuvable"));
        if (!o.getPubliePar().getId().equals(utilisateurId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces refuse");
        }
        o.setStatut(Opportunite.StatutOpportunite.PUBLIEE.name());
        o.setDatePublication(Instant.now());
        return toResponse(opportuniteRepository.save(o));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OpportuniteResponse> mesOpportunites(Long utilisateurId, org.springframework.data.domain.Pageable pageable) {
        return opportuniteRepository.findByPublieParIdAndEstSupprimeLogiqueFalse(utilisateurId, pageable).map(this::toResponse);
    }

    @Override
    public OpportuniteResponse modifier(Long utilisateurId, Long id, CreerOpportuniteRequest req) {
        Opportunite o = obtenirOwned(utilisateurId, id);
        o.setTypeOpportunite(req.typeOpportunite()); o.setTitre(req.titre()); o.setDescription(req.description());
        o.setOrganisationNom(req.organisationNom()); o.setLocalisationTextuelle(req.localisationTextuelle()); o.setDateLimite(req.dateLimite());
        o.setCategorie(req.categorieId() == null ? null : categorieRepository.findById(req.categorieId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categorie introuvable")));
        if (Opportunite.StatutOpportunite.PUBLIEE.name().equals(o.getStatut())) {
            o.setStatut(Opportunite.StatutOpportunite.BROUILLON.name()); o.setDatePublication(null);
        }
        return toResponse(opportuniteRepository.save(o));
    }

    @Override
    public void supprimer(Long utilisateurId, Long id) {
        Opportunite o = obtenirOwned(utilisateurId, id);
        o.setEstSupprimeLogique(true); o.setStatut(Opportunite.StatutOpportunite.SUPPRIMEE.name());
        opportuniteRepository.save(o);
    }

    private Opportunite obtenirOwned(Long utilisateurId, Long id) {
        Opportunite o = opportuniteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Opportunite introuvable"));
        if (Boolean.TRUE.equals(o.getEstSupprimeLogique())) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Opportunite introuvable");
        if (!o.getPubliePar().getId().equals(utilisateurId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces refuse");
        return o;
    }

    private OpportuniteResponse toResponse(Opportunite o) {
        return new OpportuniteResponse(
                o.getId(),
                o.getReferencePublique(),
                o.getTypeOpportunite(),
                o.getTitre(),
                o.getDescription(),
                o.getOrganisationNom(),
                o.getLocalisationTextuelle(),
                o.getCategorie() != null ? o.getCategorie().getId() : null,
                o.getStatut(),
                o.getDatePublication(),
                o.getDateLimite()
        );
    }
}
