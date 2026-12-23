package bi.bss.backend.entreprise.service;

import bi.bss.backend.entreprise.dto.request.AjouterActiviteEntrepriseRequest;
import bi.bss.backend.entreprise.dto.request.AjouterSpecialiteEntrepriseRequest;
import bi.bss.backend.entreprise.dto.request.AjouterZoneInterventionRequest;
import bi.bss.backend.entreprise.dto.request.CreerOuMettreAJourEntrepriseRequest;
import bi.bss.backend.entreprise.dto.response.ActiviteEntrepriseResponse;
import bi.bss.backend.entreprise.dto.response.EntrepriseResponse;
import bi.bss.backend.entreprise.dto.response.SpecialiteEntrepriseResponse;
import bi.bss.backend.entreprise.dto.response.ZoneInterventionResponse;
import bi.bss.backend.entreprise.entity.ActiviteEntreprise;
import bi.bss.backend.entreprise.entity.SecteurActivite;
import bi.bss.backend.entreprise.entity.SpecialiteEntreprise;
import bi.bss.backend.entreprise.entity.ZoneInterventionEntreprise;
import bi.bss.backend.entreprise.exception.EntrepriseNonTrouveeException;
import bi.bss.backend.entreprise.repository.ActiviteEntrepriseRepository;
import bi.bss.backend.entreprise.repository.SecteurActiviteRepository;
import bi.bss.backend.entreprise.repository.SpecialiteEntrepriseRepository;
import bi.bss.backend.entreprise.repository.ZoneInterventionEntrepriseRepository;
import bi.bss.backend.enums.StatutVerificationEntreprise;
import bi.bss.backend.geographie.entity.Commune;
import bi.bss.backend.geographie.entity.Localisation;
import bi.bss.backend.geographie.entity.Province;
import bi.bss.backend.geographie.repository.CommuneRepository;
import bi.bss.backend.geographie.repository.LocalisationRepository;
import bi.bss.backend.geographie.repository.ProvinceRepository;
import bi.bss.backend.profil.entity.ProfilEntreprise;
import bi.bss.backend.profil.repository.ProfilEntrepriseRepository;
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
public class EntrepriseServiceImpl implements EntrepriseService {

    private final UtilisateurRepository utilisateurRepository;
    private final ProfilEntrepriseRepository profilEntrepriseRepository;
    private final LocalisationRepository localisationRepository;
    private final SecteurActiviteRepository secteurActiviteRepository;
    private final ActiviteEntrepriseRepository activiteEntrepriseRepository;
    private final SpecialiteEntrepriseRepository specialiteEntrepriseRepository;
    private final ProvinceRepository provinceRepository;
    private final CommuneRepository communeRepository;
    private final ZoneInterventionEntrepriseRepository zoneInterventionEntrepriseRepository;

    @Override
    @Transactional(readOnly = true)
    public EntrepriseResponse monProfil(Long utilisateurId) {
        ProfilEntreprise p = profilEntrepriseRepository.findByUtilisateurId(utilisateurId)
                .orElseThrow(() -> new EntrepriseNonTrouveeException("Profil entreprise introuvable"));
        return toResponse(p);
    }

    @Override
    public EntrepriseResponse creerOuMettreAJour(Long utilisateurId, CreerOuMettreAJourEntrepriseRequest req) {
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));

        ProfilEntreprise p = profilEntrepriseRepository.findByUtilisateurId(utilisateurId).orElse(null);
        boolean nouveau = p == null;
        if (nouveau) {
            p = new ProfilEntreprise();
            p.setUtilisateur(utilisateur);
            p.setStatutVerification(StatutVerificationEntreprise.EN_ATTENTE);
            p.setEstSupprime(false);
            p.setCreePar(utilisateurId);
        } else {
            p.setModifiePar(utilisateurId);
        }

        p.setNomOfficiel(req.nomOfficiel());
        p.setNomCommercial(req.nomCommercial());
        p.setNumeroEnregistrement(req.numeroEnregistrement());
        p.setIdentifiantFiscal(req.identifiantFiscal());
        p.setDescriptionActivite(req.descriptionActivite());
        p.setTelephoneEntreprise(req.telephoneEntreprise());
        p.setEmailEntreprise(req.emailEntreprise());
        p.setAdresse(req.adresse());

        if (req.localisationId() != null) {
            Localisation loc = localisationRepository.findById(req.localisationId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Localisation introuvable"));
            p.setLocalisation(loc);
        } else {
            p.setLocalisation(null);
        }

        ProfilEntreprise saved = profilEntrepriseRepository.save(p);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActiviteEntrepriseResponse> listerActivites(Long utilisateurId) {
        ProfilEntreprise p = requireProfil(utilisateurId);
        return activiteEntrepriseRepository.findByProfilEntrepriseId(p.getId()).stream()
                .map(this::toActiviteResponse)
                .toList();
    }

    @Override
    public ActiviteEntrepriseResponse ajouterActivite(Long utilisateurId, AjouterActiviteEntrepriseRequest req) {
        ProfilEntreprise p = requireProfil(utilisateurId);
        ActiviteEntreprise a = new ActiviteEntreprise();
        a.setProfilEntreprise(p);
        a.setLibelle(req.libelle());
        a.setDescription(req.description());
        if (req.secteurActiviteId() != null) {
            SecteurActivite sa = secteurActiviteRepository.findById(req.secteurActiviteId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Secteur d'activite introuvable"));
            a.setSecteurActivite(sa);
        }
        return toActiviteResponse(activiteEntrepriseRepository.save(a));
    }

    @Override
    public void supprimerActivite(Long utilisateurId, Long activiteId) {
        ProfilEntreprise p = requireProfil(utilisateurId);
        ActiviteEntreprise a = activiteEntrepriseRepository.findById(activiteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Activite introuvable"));
        if (!a.getProfilEntreprise().getId().equals(p.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces refuse");
        }
        activiteEntrepriseRepository.delete(a);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpecialiteEntrepriseResponse> listerSpecialites(Long utilisateurId) {
        ProfilEntreprise p = requireProfil(utilisateurId);
        return specialiteEntrepriseRepository.findByProfilEntrepriseId(p.getId()).stream()
                .map(s -> new SpecialiteEntrepriseResponse(s.getId(), s.getLibelle(), s.getDateCreation()))
                .toList();
    }

    @Override
    public SpecialiteEntrepriseResponse ajouterSpecialite(Long utilisateurId, AjouterSpecialiteEntrepriseRequest req) {
        ProfilEntreprise p = requireProfil(utilisateurId);
        String libelle = req.libelle().trim();
        if (specialiteEntrepriseRepository.existsByProfilEntrepriseIdAndLibelleIgnoreCase(p.getId(), libelle)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Specialite deja ajoutee");
        }
        SpecialiteEntreprise s = new SpecialiteEntreprise();
        s.setProfilEntreprise(p);
        s.setLibelle(libelle);
        s = specialiteEntrepriseRepository.save(s);
        return new SpecialiteEntrepriseResponse(s.getId(), s.getLibelle(), s.getDateCreation());
    }

    @Override
    public void supprimerSpecialite(Long utilisateurId, Long specialiteId) {
        ProfilEntreprise p = requireProfil(utilisateurId);
        SpecialiteEntreprise s = specialiteEntrepriseRepository.findById(specialiteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Specialite introuvable"));
        if (!s.getProfilEntreprise().getId().equals(p.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces refuse");
        }
        specialiteEntrepriseRepository.delete(s);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ZoneInterventionResponse> listerZonesIntervention(Long utilisateurId) {
        ProfilEntreprise p = requireProfil(utilisateurId);
        return zoneInterventionEntrepriseRepository.findByProfilEntrepriseId(p.getId()).stream()
                .map(this::toZoneResponse)
                .toList();
    }

    @Override
    public ZoneInterventionResponse ajouterZoneIntervention(Long utilisateurId, AjouterZoneInterventionRequest req) {
        ProfilEntreprise p = requireProfil(utilisateurId);
        if (req.provinceId() == null && req.communeId() == null && (req.libelleZone() == null || req.libelleZone().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preciser une province, une commune ou un libelle");
        }
        ZoneInterventionEntreprise z = new ZoneInterventionEntreprise();
        z.setProfilEntreprise(p);
        appliquerZone(z, req);
        return toZoneResponse(zoneInterventionEntrepriseRepository.save(z));
    }

    @Override
    public ZoneInterventionResponse mettreAJourZoneIntervention(Long utilisateurId, Long zoneId, AjouterZoneInterventionRequest req) {
        ProfilEntreprise p = requireProfil(utilisateurId);
        if (req.provinceId() == null && req.communeId() == null && (req.libelleZone() == null || req.libelleZone().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preciser une province, une commune ou un libelle");
        }
        ZoneInterventionEntreprise z = zoneInterventionEntrepriseRepository.findById(zoneId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Zone introuvable"));
        if (!z.getProfilEntreprise().getId().equals(p.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces refuse");
        }
        appliquerZone(z, req);
        return toZoneResponse(zoneInterventionEntrepriseRepository.save(z));
    }

    private void appliquerZone(ZoneInterventionEntreprise z, AjouterZoneInterventionRequest req) {
        if (req.provinceId() != null) {
            Province pr = provinceRepository.findById(req.provinceId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Province introuvable"));
            z.setProvince(pr);
        } else {
            z.setProvince(null);
        }
        if (req.communeId() != null) {
            Commune c = communeRepository.findById(req.communeId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Commune introuvable"));
            z.setCommune(c);
        } else {
            z.setCommune(null);
        }
        z.setLibelleZone(req.libelleZone() == null ? null : req.libelleZone().trim());
    }

    @Override
    public void supprimerZoneIntervention(Long utilisateurId, Long zoneId) {
        ProfilEntreprise p = requireProfil(utilisateurId);
        ZoneInterventionEntreprise z = zoneInterventionEntrepriseRepository.findById(zoneId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Zone introuvable"));
        if (!z.getProfilEntreprise().getId().equals(p.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces refuse");
        }
        zoneInterventionEntrepriseRepository.delete(z);
    }

    private ProfilEntreprise requireProfil(Long utilisateurId) {
        return profilEntrepriseRepository.findByUtilisateurId(utilisateurId)
                .orElseThrow(() -> new EntrepriseNonTrouveeException("Profil entreprise introuvable. Creez d'abord votre profil."));
    }

    private EntrepriseResponse toResponse(ProfilEntreprise p) {
        return new EntrepriseResponse(
                p.getId(),
                p.getUtilisateur() != null ? p.getUtilisateur().getId() : null,
                p.getNomOfficiel(),
                p.getNomCommercial(),
                p.getNumeroEnregistrement(),
                p.getIdentifiantFiscal(),
                p.getDescriptionActivite(),
                p.getTelephoneEntreprise(),
                p.getEmailEntreprise(),
                p.getAdresse(),
                p.getLocalisation() != null ? p.getLocalisation().getId() : null,
                p.getStatutVerification(),
                p.getDocumentLogo() != null ? p.getDocumentLogo().getId() : null,
                Boolean.TRUE.equals(p.getEstSupprime()),
                p.getDateCreation(),
                p.getDateModification()
        );
    }

    private ActiviteEntrepriseResponse toActiviteResponse(ActiviteEntreprise a) {
        return new ActiviteEntrepriseResponse(
                a.getId(),
                a.getLibelle(),
                a.getDescription(),
                a.getSecteurActivite() != null ? a.getSecteurActivite().getId() : null,
                a.getSecteurActivite() != null ? a.getSecteurActivite().getLibelle() : null,
                a.getDateCreation()
        );
    }

    private ZoneInterventionResponse toZoneResponse(ZoneInterventionEntreprise z) {
        return new ZoneInterventionResponse(
                z.getId(),
                z.getProvince() != null ? z.getProvince().getId() : null,
                z.getCommune() != null ? z.getCommune().getId() : null,
                z.getLibelleZone(),
                z.getDateCreation()
        );
    }
}
