package bi.bss.backend.profil.controller;

import bi.bss.backend.enums.StatutVerificationEntreprise;
import bi.bss.backend.profil.dto.CitoyenDtos;
import bi.bss.backend.profil.service.EntrepriseService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Profils - Entreprises", description = "Gestion des profils entreprises.")
@RestController("entrepriseProfilController")
@RequestMapping("/api/entreprises")
public class EntrepriseController {

    private final EntrepriseService entrepriseService;

    public EntrepriseController(EntrepriseService entrepriseService) {
        this.entrepriseService = entrepriseService;
    }

    @GetMapping("/moi")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public CitoyenDtos.ProfilEntrepriseReponse profilCourant() {
        return entrepriseService.profilCourant();
    }

    @PutMapping("/moi")
    @PreAuthorize("hasRole('ENTREPRISE')")
    public CitoyenDtos.ProfilEntrepriseReponse mettreAJourProfil(
            @Valid @RequestBody CitoyenDtos.ProfilEntrepriseRequete requete) {
        return entrepriseService.mettreAJourProfil(requete);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('INSTITUTION_GERER','UTILISATEUR_CONSULTER')")
    public List<CitoyenDtos.ProfilEntrepriseReponse> lister(
            @RequestParam(required = false) StatutVerificationEntreprise statut) {
        return entrepriseService.lister(statut);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('INSTITUTION_GERER','UTILISATEUR_CONSULTER')")
    public CitoyenDtos.ProfilEntrepriseReponse consulter(@PathVariable Long id) {
        return entrepriseService.consulter(id);
    }

    @PostMapping("/{id}/verifications")
    @PreAuthorize("hasAnyAuthority('PUBLIC_AGENT_VALIDER','UTILISATEUR_MODIFIER')")
    public CitoyenDtos.ProfilEntrepriseReponse verifier(@PathVariable Long id,
                                                        @Valid @RequestBody CitoyenDtos.VerificationEntrepriseRequete requete) {
        return entrepriseService.verifier(id, requete);
    }

    @PostMapping("/{id}/decisions")
    @PreAuthorize("hasAnyAuthority('PUBLIC_AGENT_VALIDER','UTILISATEUR_MODIFIER')")
    public CitoyenDtos.ProfilEntrepriseReponse decider(@PathVariable Long id,
                                                       @Valid @RequestBody CitoyenDtos.DecisionEntrepriseRequete requete) {
        return entrepriseService.decider(id, requete);
    }
}
