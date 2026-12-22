package bi.bss.backend.langue.controller;

import bi.bss.backend.langue.dto.LangueDtos;
import bi.bss.backend.langue.service.LangueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Langues", description = "Gestion des langues.")
@RestController
@RequestMapping("/api")
public class LangueController {

    private final LangueService langueService;

    public LangueController(LangueService langueService) {
        this.langueService = langueService;
    }

    @GetMapping("/public/langues")
    public List<LangueDtos.LangueReponse> listerLangues() {
        return langueService.listerLangues();
    }

    @GetMapping("/public/traductions/{codeLangue}")
    public List<LangueDtos.TraductionReponse> listerTraductions(@PathVariable String codeLangue) {
        return langueService.listerTraductions(codeLangue);
    }

    @GetMapping("/public/traductions/{codeLangue}/{cle}")
    public LangueDtos.TraductionReponse traduire(@PathVariable String codeLangue,
                                                @PathVariable String cle) {
        return langueService.traduire(codeLangue, cle);
    }

    @PostMapping("/langues")
    @PreAuthorize("hasRole('SUPER_ADMINISTRATEUR') or hasAnyAuthority('LANGUE_GERER','UTILISATEUR_MODIFIER')")
    public ResponseEntity<LangueDtos.LangueReponse> creerLangue(
            @Valid @RequestBody LangueDtos.LangueRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(langueService.creerLangue(requete));
    }

    @PostMapping("/traductions")
    @PreAuthorize("hasRole('SUPER_ADMINISTRATEUR') or hasAnyAuthority('LANGUE_GERER','UTILISATEUR_MODIFIER')")
    public ResponseEntity<LangueDtos.TraductionReponse> creerTraduction(
            @Valid @RequestBody LangueDtos.TraductionRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(langueService.creerTraduction(requete));
    }

    @GetMapping("/langues/preference")
    @PreAuthorize("isAuthenticated()")
    public LangueDtos.PreferenceLangueReponse preferenceCourante() {
        return langueService.preferenceCourante();
    }

    @PutMapping("/langues/preference")
    @PreAuthorize("isAuthenticated()")
    public LangueDtos.PreferenceLangueReponse definirPreference(
            @Valid @RequestBody LangueDtos.PreferenceLangueRequete requete) {
        return langueService.definirPreference(requete);
    }
}
