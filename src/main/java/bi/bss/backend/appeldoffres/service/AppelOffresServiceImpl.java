package bi.bss.backend.appeldoffres.service;

import bi.bss.backend.appeldoffres.dto.AppelOffresResponse;
import bi.bss.backend.appeldoffres.dto.CreerAppelOffresRequest;
import bi.bss.backend.appeldoffres.entity.AppelOffres;
import bi.bss.backend.appeldoffres.entity.DocumentAppelOffres;
import bi.bss.backend.appeldoffres.repository.AppelOffresRepository;
import bi.bss.backend.appeldoffres.repository.DocumentAppelOffresRepository;
import bi.bss.backend.common.exception.AccesRefuseException;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.document.repository.DocumentRepository;
import bi.bss.backend.institution.repository.InstitutionPubliqueRepository;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import bi.bss.backend.securite.security.SecuriteUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AppelOffresServiceImpl implements AppelOffresService {

    private final AppelOffresRepository repository;
    private final UtilisateurRepository utilisateurRepository;
    private final InstitutionPubliqueRepository institutionRepository;
    private final DocumentRepository documentRepository;
    private final DocumentAppelOffresRepository documentAppelOffresRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<AppelOffresResponse> listerPublies(Pageable pageable) {
        return repository.findByStatutAndEstSupprimeLogiqueFalse(AppelOffres.StatutAppelOffres.PUBLIE.name(), pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AppelOffresResponse obtenir(Long id) {
        AppelOffres a = repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appel d'offres introuvable"));
        if (Boolean.TRUE.equals(a.getEstSupprimeLogique())) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Appel d'offres introuvable");
        return toResponse(a);
    }

    @Override
    public AppelOffresResponse creer(Long utilisateurId, CreerAppelOffresRequest req) {
        Utilisateur u = utilisateurRepository.findById(utilisateurId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
        AppelOffres a = new AppelOffres();
        a.setPubliePar(u);
        appliquer(a, req);
        a.setStatut(AppelOffres.StatutAppelOffres.BROUILLON.name());
        return toResponse(repository.save(a));
    }

    @Override
    public AppelOffresResponse publier(Long utilisateurId, Long id) {
        AppelOffres a = chargerProprietaire(utilisateurId, id);
        a.setStatut(AppelOffres.StatutAppelOffres.PUBLIE.name());
        a.setDatePublication(Instant.now());
        return toResponse(repository.save(a));
    }

    @Override
    public AppelOffresResponse modifier(Long utilisateurId, Long id, CreerAppelOffresRequest req) {
        AppelOffres a = chargerProprietaire(utilisateurId, id);
        appliquer(a, req);
        return toResponse(repository.save(a));
    }

    @Override
    public void archiver(Long utilisateurId, Long id) {
        AppelOffres a = chargerProprietaire(utilisateurId, id);
        a.setEstArchive(true);
        a.setStatut(AppelOffres.StatutAppelOffres.ARCHIVE.name());
        repository.save(a);
    }

    @Override
    public void supprimer(Long utilisateurId, Long id) {
        AppelOffres a = chargerProprietaire(utilisateurId, id);
        a.setEstSupprimeLogique(true);
        repository.save(a);
    }

    @Override
    public List<java.util.Map<String, Object>> listerDocuments(Long id) {
        return documentAppelOffresRepository.findByAppelOffresId(id).stream().map(d -> {
            java.util.Map<String, Object> m = new java.util.HashMap<>();
            m.put("id", d.getId()); m.put("appelOffresId", d.getAppelOffres().getId()); m.put("documentId", d.getDocument().getId()); m.put("libelle", d.getLibelle());
            return m;
        }).toList();
    }

    @Override
    public java.util.Map<String, Object> ajouterDocument(Long utilisateurId, Long id, Long documentId, String libelle) {
        AppelOffres a = chargerProprietaire(utilisateurId, id);
        if (documentAppelOffresRepository.existsByAppelOffresIdAndDocumentId(id, documentId)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Document deja ajoute");
        DocumentAppelOffres d = new DocumentAppelOffres();
        d.setAppelOffres(a);
        d.setDocument(documentRepository.findById(documentId).orElseThrow(() -> new RessourceNotFoundException("Document", documentId)));
        d.setLibelle(libelle);
        d = documentAppelOffresRepository.save(d);
        java.util.Map<String, Object> m = new java.util.HashMap<>();
        m.put("id", d.getId()); m.put("appelOffresId", a.getId()); m.put("documentId", d.getDocument().getId()); m.put("libelle", d.getLibelle());
        return m;
    }

    private void appliquer(AppelOffres a, CreerAppelOffresRequest req) {
        boolean officiel = Boolean.TRUE.equals(req.estOfficielPublic()) && SecuriteUtils.aRole("PUBLIC_AGENT");
        a.setEstOfficielPublic(officiel);
        if (officiel) {
            if (req.institutionId() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "institutionId requis pour un appel officiel");
            a.setInstitutionPublique(institutionRepository.findById(req.institutionId()).orElseThrow(() -> new RessourceNotFoundException("Institution publique", req.institutionId())));
        } else {
            a.setInstitutionPublique(null);
        }
        a.setTitre(req.titre());
        a.setDescription(req.description());
        a.setOrganismeNom(req.organismeNom());
        a.setLocalisationTextuelle(req.localisationTextuelle());
        a.setDateLimite(req.dateLimite());
    }

    private AppelOffres chargerProprietaire(Long utilisateurId, Long id) {
        AppelOffres a = repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appel d'offres introuvable"));
        if (!a.getPubliePar().getId().equals(utilisateurId) && !SecuriteUtils.aRole("SUPER_ADMINISTRATEUR")) {
            throw new AccesRefuseException("Acces refuse");
        }
        return a;
    }

    private AppelOffresResponse toResponse(AppelOffres a) {
        return new AppelOffresResponse(
                a.getId(), a.getReferencePublique(), a.getTitre(), a.getDescription(), a.getOrganismeNom(),
                a.getLocalisationTextuelle(), a.getEstOfficielPublic(), a.getStatut(), a.getDatePublication(), a.getDateLimite(),
                a.getInstitutionPublique() == null ? null : a.getInstitutionPublique().getId(), a.getEstArchive()
        );
    }
}
