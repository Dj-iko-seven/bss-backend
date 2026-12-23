package bi.bss.backend.cms.service;

import bi.bss.backend.audit.service.AuditService;
import bi.bss.backend.cms.dto.CmsDtos;
import bi.bss.backend.cms.entity.CarteCms;
import bi.bss.backend.cms.entity.MediaCms;
import bi.bss.backend.cms.entity.PageCms;
import bi.bss.backend.cms.entity.SectionCms;
import bi.bss.backend.cms.entity.VersionCms;
import bi.bss.backend.cms.repository.CarteCmsRepository;
import bi.bss.backend.cms.repository.MediaCmsRepository;
import bi.bss.backend.cms.repository.PageCmsRepository;
import bi.bss.backend.cms.repository.SectionCmsRepository;
import bi.bss.backend.cms.repository.VersionCmsRepository;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.common.exception.ConflitException;
import bi.bss.backend.document.entity.Document;
import bi.bss.backend.document.repository.DocumentRepository;
import bi.bss.backend.enums.StatutCms;
import bi.bss.backend.securite.security.SecuriteUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.List;

@Service
public class CmsService {

    private final PageCmsRepository pageRepository;
    private final SectionCmsRepository sectionRepository;
    private final CarteCmsRepository carteRepository;
    private final MediaCmsRepository mediaRepository;
    private final VersionCmsRepository versionRepository;
    private final DocumentRepository documentRepository;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public CmsService(PageCmsRepository pageRepository,
                      SectionCmsRepository sectionRepository,
                      CarteCmsRepository carteRepository,
                      MediaCmsRepository mediaRepository,
                      VersionCmsRepository versionRepository,
                      DocumentRepository documentRepository,
                      AuditService auditService,
                      ObjectMapper objectMapper) {
        this.pageRepository = pageRepository;
        this.sectionRepository = sectionRepository;
        this.carteRepository = carteRepository;
        this.mediaRepository = mediaRepository;
        this.versionRepository = versionRepository;
        this.documentRepository = documentRepository;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<CmsDtos.PageReponse> listerPagesPubliees() {
        return pageRepository.findByStatut(StatutCms.PUBLIE).stream().map(this::mapperPage).toList();
    }

    @Transactional(readOnly = true)
    public CmsDtos.PageDetailReponse pagePublique(String code) {
        PageCms page = pageRepository.findByCodeIgnoreCase(code.trim())
                .filter(p -> p.getStatut() == StatutCms.PUBLIE)
                .orElseThrow(() -> new RessourceNotFoundException("Page CMS publiee avec le code " + code));
        return construireDetail(page, true);
    }

    @Transactional(readOnly = true)
    public List<CmsDtos.PageReponse> listerPages() {
        return pageRepository.findAll().stream().map(this::mapperPage).toList();
    }

    @Transactional(readOnly = true)
    public CmsDtos.PageDetailReponse detailPage(Long id) {
        return construireDetail(chargerPage(id), false);
    }

    @Transactional
    public CmsDtos.PageReponse creerPage(CmsDtos.PageRequete requete) {
        String code = requete.code().trim();
        if (pageRepository.findByCodeIgnoreCase(code).isPresent()) {
            throw new ConflitException("Une page CMS existe deja avec le code " + code);
        }
        PageCms page = new PageCms();
        page.setCode(code);
        page.setTitre(requete.titre());
        page.setStatut(StatutCms.BROUILLON);
        page.setCreePar(SecuriteUtils.utilisateurId());
        page = pageRepository.save(page);
        auditService.auditer(SecuriteUtils.utilisateurId(), "CREATION_PAGE_CMS", "page_cms", page.getId());
        return mapperPage(page);
    }

    @Transactional
    public CmsDtos.PageReponse modifierPage(Long id, CmsDtos.PageRequete requete) {
        PageCms page = chargerPage(id);
        page.setCode(requete.code());
        page.setTitre(requete.titre());
        page.setModifiePar(SecuriteUtils.utilisateurId());
        page = pageRepository.save(page);
        creerVersion(page);
        return mapperPage(page);
    }

    @Transactional
    public CmsDtos.PageReponse changerStatutPage(Long id, StatutCms statut) {
        PageCms page = chargerPage(id);
        page.setStatut(statut);
        page.setModifiePar(SecuriteUtils.utilisateurId());
        if (statut == StatutCms.PUBLIE) {
            page.setDatePublication(Instant.now());
        }
        page = pageRepository.save(page);
        creerVersion(page);
        return mapperPage(page);
    }

    @Transactional
    public void supprimerPage(Long id) {
        PageCms page = chargerPage(id);
        page.setStatut(StatutCms.ARCHIVE);
        page.setModifiePar(SecuriteUtils.utilisateurId());
        pageRepository.save(page);
        creerVersion(page);
    }

    @Transactional(readOnly = true)
    public List<CmsDtos.SectionReponse> listerSections(Long pageId) {
        chargerPage(pageId);
        return sectionRepository.findByPageIdOrderByOrdreAffichageAsc(pageId).stream()
                .map(this::mapperSection).toList();
    }

    @Transactional
    public CmsDtos.SectionReponse ajouterSection(Long pageId, CmsDtos.SectionRequete requete) {
        SectionCms section = new SectionCms();
        section.setPage(chargerPage(pageId));
        appliquerSection(section, requete);
        section = sectionRepository.save(section);
        creerVersion(section.getPage());
        return mapperSection(section);
    }

    @Transactional
    public CmsDtos.SectionReponse modifierSection(Long id, CmsDtos.SectionRequete requete) {
        SectionCms section = sectionRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Section CMS", id));
        appliquerSection(section, requete);
        section = sectionRepository.save(section);
        creerVersion(section.getPage());
        return mapperSection(section);
    }

    @Transactional
    public void supprimerSection(Long id) {
        SectionCms section = sectionRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Section CMS", id));
        PageCms page = section.getPage();
        creerVersion(page);
        carteRepository.deleteAll(carteRepository.findBySectionIdOrderByOrdreAffichageAsc(id));
        sectionRepository.delete(section);
    }

    @Transactional(readOnly = true)
    public List<CmsDtos.CarteReponse> listerCartes(Long sectionId) {
        return carteRepository.findBySectionIdOrderByOrdreAffichageAsc(sectionId).stream()
                .map(this::mapperCarte).toList();
    }

    @Transactional
    public CmsDtos.CarteReponse ajouterCarte(Long sectionId, CmsDtos.CarteRequete requete) {
        CarteCms carte = new CarteCms();
        carte.setSection(chargerSection(sectionId));
        appliquerCarte(carte, requete);
        carte = carteRepository.save(carte);
        creerVersion(carte.getSection().getPage());
        return mapperCarte(carte);
    }

    @Transactional
    public CmsDtos.CarteReponse modifierCarte(Long id, CmsDtos.CarteRequete requete) {
        CarteCms carte = carteRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Carte CMS", id));
        appliquerCarte(carte, requete);
        carte = carteRepository.save(carte);
        creerVersion(carte.getSection().getPage());
        return mapperCarte(carte);
    }

    @Transactional
    public void supprimerCarte(Long id) {
        CarteCms carte = carteRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Carte CMS", id));
        PageCms page = carte.getSection().getPage();
        creerVersion(page);
        carteRepository.delete(carte);
    }

    @Transactional(readOnly = true)
    public List<CmsDtos.MediaReponse> listerMedias() {
        return mediaRepository.findAll().stream().map(this::mapperMedia).toList();
    }

    @Transactional
    public CmsDtos.MediaReponse ajouterMedia(CmsDtos.MediaRequete requete) {
        MediaCms media = new MediaCms();
        media.setDocument(chargerDocument(requete.documentId()));
        media.setLegende(requete.legende());
        media.setOrdreAffichage(requete.ordreAffichage() == null ? 0 : requete.ordreAffichage());
        return mapperMedia(mediaRepository.save(media));
    }

    @Transactional
    public void supprimerMedia(Long id) {
        mediaRepository.delete(mediaRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Media CMS", id)));
    }

    @Transactional(readOnly = true)
    public List<CmsDtos.VersionReponse> listerVersions(Long pageId) {
        chargerPage(pageId);
        return versionRepository.findByPageIdOrderByNumeroDesc(pageId).stream()
                .map(this::mapperVersion).toList();
    }

    @Transactional
    public CmsDtos.PageDetailReponse restaurerVersion(Long pageId, Long versionId) {
        PageCms page = chargerPage(pageId);
        VersionCms version = versionRepository.findById(versionId)
                .filter(candidate -> candidate.getPage().getId().equals(pageId))
                .orElseThrow(() -> new RessourceNotFoundException("Version CMS", versionId));

        CmsDtos.PageDetailReponse snapshot;
        try {
            snapshot = objectMapper.readValue(version.getContenuSnapshot(), CmsDtos.PageDetailReponse.class);
        } catch (Exception ex) {
            throw new IllegalStateException("Impossible de lire la version CMS " + versionId, ex);
        }

        // Keep the content being replaced as a new immutable history entry.
        creerVersion(page);
        for (SectionCms section : sectionRepository.findByPageIdOrderByOrdreAffichageAsc(pageId)) {
            carteRepository.deleteAll(carteRepository.findBySectionIdOrderByOrdreAffichageAsc(section.getId()));
            sectionRepository.delete(section);
        }

        page.setCode(snapshot.page().code());
        page.setTitre(snapshot.page().titre());
        page.setStatut(snapshot.page().statut());
        page.setDatePublication(snapshot.page().datePublication());
        page.setModifiePar(SecuriteUtils.utilisateurId());
        if (page.getStatut() == StatutCms.PUBLIE && page.getDatePublication() == null) {
            page.setDatePublication(Instant.now());
        }
        pageRepository.saveAndFlush(page);

        for (CmsDtos.SectionDetailReponse sectionDetail : snapshot.sections()) {
            SectionCms section = new SectionCms();
            section.setPage(page);
            CmsDtos.SectionReponse sectionData = sectionDetail.section();
            section.setCode(sectionData.code());
            section.setTitre(sectionData.titre());
            section.setContenu(sectionData.contenu());
            section.setOrdreAffichage(sectionData.ordreAffichage());
            section.setEstVisible(sectionData.estVisible());
            section = sectionRepository.save(section);

            for (CmsDtos.CarteReponse carteData : sectionDetail.cartes()) {
                CarteCms carte = new CarteCms();
                carte.setSection(section);
                carte.setTitre(carteData.titre());
                carte.setDescription(carteData.description());
                carte.setLien(carteData.lien());
                carte.setOrdreAffichage(carteData.ordreAffichage());
                carteRepository.save(carte);
            }
        }

        VersionCms restored = new VersionCms();
        restored.setPage(page);
        restored.setNumero(versionRepository.findFirstByPageIdOrderByNumeroDesc(pageId)
                .map(existing -> existing.getNumero() + 1).orElse(1));
        restored.setStatut(page.getStatut());
        restored.setCreePar(SecuriteUtils.utilisateurId());
        restored.setEstRestauree(true);
        // The new entry records exactly what is now live; the selected historical row remains intact.
        restored.setContenuSnapshot(serialiserSnapshot(page));
        versionRepository.save(restored);
        auditService.auditer(SecuriteUtils.utilisateurId(), "RESTAURATION_VERSION_CMS", "page_cms", pageId);
        return construireDetail(page, false);
    }

    private void creerVersion(PageCms page) {
        int numero = versionRepository.findFirstByPageIdOrderByNumeroDesc(page.getId())
                .map(version -> version.getNumero() + 1)
                .orElse(1);
        VersionCms version = new VersionCms();
        version.setPage(page);
        version.setNumero(numero);
        version.setStatut(page.getStatut());
        version.setCreePar(SecuriteUtils.utilisateurId());
        version.setContenuSnapshot(serialiserSnapshot(page));
        versionRepository.save(version);
    }

    private String serialiserSnapshot(PageCms page) {
        List<CmsDtos.SectionDetailReponse> sections = sectionRepository
                .findByPageIdOrderByOrdreAffichageAsc(page.getId()).stream()
                .map(section -> new CmsDtos.SectionDetailReponse(
                        mapperSection(section),
                        carteRepository.findBySectionIdOrderByOrdreAffichageAsc(section.getId()).stream()
                                .map(this::mapperCarte).toList()))
                .toList();
        try {
            return objectMapper.writeValueAsString(
                    new CmsDtos.PageDetailReponse(mapperPage(page), sections));
        } catch (Exception ex) {
            throw new IllegalStateException("Impossible de serialiser la version CMS", ex);
        }
    }

    private CmsDtos.PageDetailReponse construireDetail(PageCms page, boolean visiblesSeulement) {
        List<CmsDtos.SectionDetailReponse> sections = sectionRepository
                .findByPageIdOrderByOrdreAffichageAsc(page.getId()).stream()
                .filter(section -> !visiblesSeulement || Boolean.TRUE.equals(section.getEstVisible()))
                .map(section -> new CmsDtos.SectionDetailReponse(
                        mapperSection(section),
                        carteRepository.findBySectionIdOrderByOrdreAffichageAsc(section.getId()).stream()
                                .map(this::mapperCarte).toList()))
                .toList();
        return new CmsDtos.PageDetailReponse(mapperPage(page), sections);
    }

    private void appliquerSection(SectionCms section, CmsDtos.SectionRequete requete) {
        section.setCode(requete.code());
        section.setTitre(requete.titre());
        section.setContenu(requete.contenu());
        section.setOrdreAffichage(requete.ordreAffichage() == null ? 0 : requete.ordreAffichage());
        section.setEstVisible(requete.estVisible() == null || requete.estVisible());
    }

    private void appliquerCarte(CarteCms carte, CmsDtos.CarteRequete requete) {
        carte.setTitre(requete.titre());
        carte.setDescription(requete.description());
        carte.setLien(requete.lien());
        carte.setOrdreAffichage(requete.ordreAffichage() == null ? 0 : requete.ordreAffichage());
    }

    private PageCms chargerPage(Long id) {
        return pageRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Page CMS", id));
    }

    private SectionCms chargerSection(Long id) {
        return sectionRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Section CMS", id));
    }

    private Document chargerDocument(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Document", id));
    }

    private CmsDtos.PageReponse mapperPage(PageCms page) {
        return new CmsDtos.PageReponse(page.getId(), page.getCode(), page.getTitre(), page.getStatut(),
                page.getDatePublication(), page.getDateCreation(), page.getDateModification());
    }

    private CmsDtos.SectionReponse mapperSection(SectionCms section) {
        return new CmsDtos.SectionReponse(section.getId(), section.getPage().getId(), section.getCode(),
                section.getTitre(), section.getContenu(), section.getOrdreAffichage(), section.getEstVisible());
    }

    private CmsDtos.CarteReponse mapperCarte(CarteCms carte) {
        return new CmsDtos.CarteReponse(carte.getId(), carte.getSection().getId(), carte.getTitre(),
                carte.getDescription(), carte.getLien(), carte.getOrdreAffichage());
    }

    private CmsDtos.MediaReponse mapperMedia(MediaCms media) {
        return new CmsDtos.MediaReponse(media.getId(), media.getDocument().getId(), media.getLegende(),
                media.getOrdreAffichage());
    }

    private CmsDtos.VersionReponse mapperVersion(VersionCms version) {
        return new CmsDtos.VersionReponse(version.getId(), version.getPage().getId(), version.getNumero(),
                version.getStatut(), version.getEstRestauree(), version.getCreePar(), version.getDateCreation());
    }
}
