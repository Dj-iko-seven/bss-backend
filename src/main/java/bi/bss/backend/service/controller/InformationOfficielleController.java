package bi.bss.backend.service.controller;

import bi.bss.backend.common.dto.MessageResponse;
import bi.bss.backend.enums.StatutCms;
import bi.bss.backend.service.dto.ServicePublicDtos;
import bi.bss.backend.service.service.InformationOfficielleService;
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
@Tag(name = "Services publics - Informations", description = "Informations officielles.")
@RestController
@RequestMapping("/api")
public class InformationOfficielleController {

    private static final String GESTION =
            "hasRole('SUPER_ADMINISTRATEUR') or hasAnyAuthority('CMS_GERER','CMS_PUBLIER','INSTITUTION_GERER','UTILISATEUR_MODIFIER')";

    private final InformationOfficielleService informationService;

    public InformationOfficielleController(InformationOfficielleService informationService) {
        this.informationService = informationService;
    }

    @GetMapping("/public/informations")
    public List<ServicePublicDtos.InformationReponse> listerPubliees(
            @RequestParam(required = false) Long institutionId) {
        return informationService.listerPubliees(institutionId);
    }

    @GetMapping("/public/informations/{id}")
    public ServicePublicDtos.InformationReponse consulterPublic(@PathVariable Long id) {
        return informationService.consulter(id);
    }

    @GetMapping("/informations")
    @PreAuthorize(GESTION)
    public List<ServicePublicDtos.InformationReponse> lister() {
        return informationService.listerToutes();
    }

    @GetMapping("/informations/{id}")
    @PreAuthorize(GESTION)
    public ServicePublicDtos.InformationReponse consulter(@PathVariable Long id) {
        return informationService.consulter(id);
    }

    @PostMapping("/informations")
    @PreAuthorize(GESTION)
    public ResponseEntity<ServicePublicDtos.InformationReponse> creer(
            @Valid @RequestBody ServicePublicDtos.InformationRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(informationService.creer(requete));
    }

    @PutMapping("/informations/{id}")
    @PreAuthorize(GESTION)
    public ServicePublicDtos.InformationReponse modifier(
            @PathVariable Long id, @Valid @RequestBody ServicePublicDtos.InformationRequete requete) {
        return informationService.modifier(id, requete);
    }

    @PatchMapping("/informations/{id}/statut")
    @PreAuthorize(GESTION)
    public ServicePublicDtos.InformationReponse changerStatut(@PathVariable Long id,
                                                              @RequestParam StatutCms statut) {
        return informationService.changerStatut(id, statut);
    }

    @DeleteMapping("/informations/{id}")
    @PreAuthorize(GESTION)
    public MessageResponse supprimer(@PathVariable Long id) {
        informationService.supprimer(id);
        return new MessageResponse("Information officielle supprimee");
    }
}
