package bi.bss.backend.cms.controller;

import bi.bss.backend.cms.dto.CmsDtos;
import bi.bss.backend.cms.service.CmsService;
import bi.bss.backend.common.dto.MessageResponse;
import bi.bss.backend.enums.StatutCms;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "CMS", description = "Gestion du contenu (CMS).")
@RestController
@RequestMapping("/api")
public class CmsController {

    private static final String GESTION =
            "hasRole('SUPER_ADMINISTRATEUR') or hasAnyAuthority('CMS_GERER','CMS_PUBLIER','UTILISATEUR_MODIFIER')";

    private final CmsService cmsService;

    public CmsController(CmsService cmsService) {
        this.cmsService = cmsService;
    }

    @GetMapping("/public/cms/pages")
    public List<CmsDtos.PageReponse> listerPagesPubliees() {
        return cmsService.listerPagesPubliees();
    }

    @GetMapping("/public/cms/pages/{code}")
    public CmsDtos.PageDetailReponse pagePublique(@PathVariable String code) {
        return cmsService.pagePublique(code);
    }

    @GetMapping("/cms/pages")
    @PreAuthorize(GESTION)
    public List<CmsDtos.PageReponse> listerPages() {
        return cmsService.listerPages();
    }

    @GetMapping("/cms/pages/{id}")
    @PreAuthorize(GESTION)
    public CmsDtos.PageDetailReponse detailPage(@PathVariable Long id) {
        return cmsService.detailPage(id);
    }

    @PostMapping("/cms/pages")
    @PreAuthorize(GESTION)
    public ResponseEntity<CmsDtos.PageReponse> creerPage(
            @Valid @RequestBody CmsDtos.PageRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cmsService.creerPage(requete));
    }

    @PutMapping("/cms/pages/{id}")
    @PreAuthorize(GESTION)
    public CmsDtos.PageReponse modifierPage(@PathVariable Long id,
                                            @Valid @RequestBody CmsDtos.PageRequete requete) {
        return cmsService.modifierPage(id, requete);
    }

    @PatchMapping("/cms/pages/{id}/statut")
    @PreAuthorize(GESTION)
    public CmsDtos.PageReponse changerStatutPage(@PathVariable Long id,
                                                 @RequestParam StatutCms statut) {
        return cmsService.changerStatutPage(id, statut);
    }

    @DeleteMapping("/cms/pages/{id}")
    @PreAuthorize(GESTION)
    public MessageResponse supprimerPage(@PathVariable Long id) {
        cmsService.supprimerPage(id);
        return new MessageResponse("Page CMS supprimee");
    }

    @GetMapping("/cms/pages/{id}/sections")
    @PreAuthorize(GESTION)
    public List<CmsDtos.SectionReponse> listerSections(@PathVariable Long id) {
        return cmsService.listerSections(id);
    }

    @PostMapping("/cms/pages/{id}/sections")
    @PreAuthorize(GESTION)
    public ResponseEntity<CmsDtos.SectionReponse> ajouterSection(
            @PathVariable Long id, @Valid @RequestBody CmsDtos.SectionRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cmsService.ajouterSection(id, requete));
    }

    @PutMapping("/cms/sections/{id}")
    @PreAuthorize(GESTION)
    public CmsDtos.SectionReponse modifierSection(@PathVariable Long id,
                                                  @Valid @RequestBody CmsDtos.SectionRequete requete) {
        return cmsService.modifierSection(id, requete);
    }

    @DeleteMapping("/cms/sections/{id}")
    @PreAuthorize(GESTION)
    public MessageResponse supprimerSection(@PathVariable Long id) {
        cmsService.supprimerSection(id);
        return new MessageResponse("Section CMS supprimee");
    }

    @GetMapping("/cms/sections/{id}/cartes")
    @PreAuthorize(GESTION)
    public List<CmsDtos.CarteReponse> listerCartes(@PathVariable Long id) {
        return cmsService.listerCartes(id);
    }

    @PostMapping("/cms/sections/{id}/cartes")
    @PreAuthorize(GESTION)
    public ResponseEntity<CmsDtos.CarteReponse> ajouterCarte(
            @PathVariable Long id, @Valid @RequestBody CmsDtos.CarteRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cmsService.ajouterCarte(id, requete));
    }

    @PutMapping("/cms/cartes/{id}")
    @PreAuthorize(GESTION)
    public CmsDtos.CarteReponse modifierCarte(@PathVariable Long id,
                                              @Valid @RequestBody CmsDtos.CarteRequete requete) {
        return cmsService.modifierCarte(id, requete);
    }

    @DeleteMapping("/cms/cartes/{id}")
    @PreAuthorize(GESTION)
    public MessageResponse supprimerCarte(@PathVariable Long id) {
        cmsService.supprimerCarte(id);
        return new MessageResponse("Carte CMS supprimee");
    }

    @GetMapping("/cms/medias")
    @PreAuthorize(GESTION)
    public List<CmsDtos.MediaReponse> listerMedias() {
        return cmsService.listerMedias();
    }

    @PostMapping("/cms/medias")
    @PreAuthorize(GESTION)
    public ResponseEntity<CmsDtos.MediaReponse> ajouterMedia(
            @Valid @RequestBody CmsDtos.MediaRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cmsService.ajouterMedia(requete));
    }

    @DeleteMapping("/cms/medias/{id}")
    @PreAuthorize(GESTION)
    public MessageResponse supprimerMedia(@PathVariable Long id) {
        cmsService.supprimerMedia(id);
        return new MessageResponse("Media CMS supprime");
    }

    @GetMapping("/cms/pages/{id}/versions")
    @PreAuthorize(GESTION)
    public List<CmsDtos.VersionReponse> listerVersions(@PathVariable Long id) {
        return cmsService.listerVersions(id);
    }

    @PostMapping("/cms/pages/{id}/versions/{versionId}/restaurer")
    @PreAuthorize(GESTION)
    public CmsDtos.PageDetailReponse restaurerVersion(@PathVariable Long id,
                                                      @PathVariable Long versionId) {
        return cmsService.restaurerVersion(id, versionId);
    }
}
