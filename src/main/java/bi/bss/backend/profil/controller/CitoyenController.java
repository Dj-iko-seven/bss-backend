package bi.bss.backend.profil.controller;

import bi.bss.backend.common.dto.MessageResponse;
import bi.bss.backend.profil.dto.CitoyenDtos;
import bi.bss.backend.profil.service.CitoyenService;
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
@Tag(name = "Profils - Citoyens", description = "Gestion des profils citoyens.")
@RestController
@RequestMapping("/api/citoyens")
public class CitoyenController {

    private final CitoyenService citoyenService;

    public CitoyenController(CitoyenService citoyenService) {
        this.citoyenService = citoyenService;
    }

    @GetMapping("/moi")
    @PreAuthorize("hasRole('CITOYEN')")
    public CitoyenDtos.ProfilCitoyenReponse profilCourant() {
        return citoyenService.profilCourant();
    }

    @PutMapping("/moi")
    @PreAuthorize("hasRole('CITOYEN')")
    public CitoyenDtos.ProfilCitoyenReponse mettreAJourProfil(
            @Valid @RequestBody CitoyenDtos.ProfilCitoyenRequete requete) {
        return citoyenService.mettreAJourProfil(requete);
    }

    @PutMapping("/moi/localisation")
    @PreAuthorize("hasRole('CITOYEN')")
    public CitoyenDtos.ProfilCitoyenReponse mettreAJourLocalisation(
            @Valid @RequestBody CitoyenDtos.LocalisationCitoyenRequete requete) {
        return citoyenService.mettreAJourLocalisation(requete);
    }

    @GetMapping("/moi/competences")
    @PreAuthorize("hasRole('CITOYEN')")
    public List<CitoyenDtos.CompetenceReponse> listerCompetences() {
        return citoyenService.listerCompetences();
    }

    @PostMapping("/moi/competences")
    @PreAuthorize("hasRole('CITOYEN')")
    public ResponseEntity<CitoyenDtos.CompetenceReponse> ajouterCompetence(
            @Valid @RequestBody CitoyenDtos.CompetenceRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(citoyenService.ajouterCompetence(requete));
    }

    @PutMapping("/moi/competences/{id}")
    @PreAuthorize("hasRole('CITOYEN')")
    public CitoyenDtos.CompetenceReponse modifierCompetence(@PathVariable Long id,
                                                            @Valid @RequestBody CitoyenDtos.CompetenceRequete requete) {
        return citoyenService.modifierCompetence(id, requete);
    }

    @DeleteMapping("/moi/competences/{id}")
    @PreAuthorize("hasRole('CITOYEN')")
    public MessageResponse supprimerCompetence(@PathVariable Long id) {
        citoyenService.supprimerCompetence(id);
        return new MessageResponse("Competence supprimee");
    }

    @GetMapping("/moi/specialites")
    @PreAuthorize("hasRole('CITOYEN')")
    public List<CitoyenDtos.SpecialiteReponse> listerSpecialites() {
        return citoyenService.listerSpecialites();
    }

    @PostMapping("/moi/specialites")
    @PreAuthorize("hasRole('CITOYEN')")
    public ResponseEntity<CitoyenDtos.SpecialiteReponse> ajouterSpecialite(
            @Valid @RequestBody CitoyenDtos.SpecialiteRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(citoyenService.ajouterSpecialite(requete));
    }

    @DeleteMapping("/moi/specialites/{id}")
    @PreAuthorize("hasRole('CITOYEN')")
    public MessageResponse supprimerSpecialite(@PathVariable Long id) {
        citoyenService.supprimerSpecialite(id);
        return new MessageResponse("Specialite retiree du profil");
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('CITOYEN_PROFIL_GERER','UTILISATEUR_CONSULTER')")
    public List<CitoyenDtos.ProfilCitoyenReponse> lister() {
        return citoyenService.listerProfils();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CITOYEN_PROFIL_GERER','UTILISATEUR_CONSULTER')")
    public CitoyenDtos.ProfilCitoyenReponse consulter(@PathVariable Long id) {
        return citoyenService.consulter(id);
    }
}
