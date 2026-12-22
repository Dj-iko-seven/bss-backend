package bi.bss.backend.institution.controller;

import bi.bss.backend.common.dto.MessageResponse;
import bi.bss.backend.institution.service.InstitutionService;
import bi.bss.backend.service.dto.ServicePublicDtos;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Institutions", description = "Gestion des institutions publiques.")
@RestController
@RequestMapping("/api")
public class InstitutionController {

    private static final String GESTION =
            "hasRole('SUPER_ADMINISTRATEUR') or hasAnyAuthority('INSTITUTION_GERER','UTILISATEUR_MODIFIER')";

    private final InstitutionService institutionService;

    public InstitutionController(InstitutionService institutionService) {
        this.institutionService = institutionService;
    }

    @GetMapping("/public/institutions")
    public List<ServicePublicDtos.InstitutionReponse> listerPubliques() {
        return institutionService.listerPubliques();
    }

    @GetMapping("/public/institutions/{id}")
    public ServicePublicDtos.InstitutionReponse consulterPublic(@PathVariable Long id) {
        return institutionService.consulter(id);
    }

    @GetMapping("/institutions")
    @PreAuthorize(GESTION)
    public List<ServicePublicDtos.InstitutionReponse> lister() {
        return institutionService.listerToutes();
    }

    @GetMapping("/institutions/{id}")
    @PreAuthorize(GESTION)
    public ServicePublicDtos.InstitutionReponse consulter(@PathVariable Long id) {
        return institutionService.consulter(id);
    }

    @PostMapping("/institutions")
    @PreAuthorize(GESTION)
    public ResponseEntity<ServicePublicDtos.InstitutionReponse> creer(
            @Valid @RequestBody ServicePublicDtos.InstitutionRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(institutionService.creer(requete));
    }

    @PutMapping("/institutions/{id}")
    @PreAuthorize(GESTION)
    public ServicePublicDtos.InstitutionReponse modifier(@PathVariable Long id,
                                                         @Valid @RequestBody ServicePublicDtos.InstitutionRequete requete) {
        return institutionService.modifier(id, requete);
    }

    @DeleteMapping("/institutions/{id}")
    @PreAuthorize(GESTION)
    public MessageResponse supprimer(@PathVariable Long id) {
        institutionService.supprimer(id);
        return new MessageResponse("Institution supprimee");
    }
}
