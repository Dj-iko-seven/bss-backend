package bi.bss.backend.administrateur.controller;

import bi.bss.backend.administrateur.dto.AdministrateurPublicDtos;
import bi.bss.backend.administrateur.service.AdministrateurPublicService;
import bi.bss.backend.enums.StatutDemandeAdminPublic;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Agents publics", description = "Gestion des demandes et profils d'agents publics.")
@RestController
@RequestMapping("/api/admin-public")
public class AdministrateurPublicController {

    private static final String GESTION =
            "hasRole('SUPER_ADMINISTRATEUR') or hasAnyAuthority('PUBLIC_AGENT_VALIDER','PUBLIC_AGENT_DEMANDE_EXAMINER','UTILISATEUR_CONSULTER','UTILISATEUR_MODIFIER')";

    private final AdministrateurPublicService administrateurService;

    public AdministrateurPublicController(AdministrateurPublicService administrateurService) {
        this.administrateurService = administrateurService;
    }

    @PostMapping("/demandes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AdministrateurPublicDtos.DemandeReponse> soumettre(
            @Valid @RequestBody AdministrateurPublicDtos.DemandeRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(administrateurService.soumettre(requete));
    }

    @GetMapping("/demandes/moi")
    @PreAuthorize("isAuthenticated()")
    public List<AdministrateurPublicDtos.DemandeReponse> listerMesDemandes() {
        return administrateurService.listerMesDemandes();
    }

    @GetMapping("/demandes/moi/{id}")
    @PreAuthorize("isAuthenticated()")
    public AdministrateurPublicDtos.DemandeDetailReponse consulterMoi(@PathVariable Long id) {
        return administrateurService.consulterMoi(id);
    }

    @GetMapping("/demandes/moi/{id}/documents")
    @PreAuthorize("isAuthenticated()")
    public List<AdministrateurPublicDtos.DocumentDemandeReponse> listerMesDocuments(@PathVariable Long id) {
        return administrateurService.listerDocuments(id);
    }

    @PostMapping("/demandes/moi/{id}/documents")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AdministrateurPublicDtos.DocumentDemandeReponse> ajouterDocument(
            @PathVariable Long id,
            @Valid @RequestBody AdministrateurPublicDtos.DocumentDemandeRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(administrateurService.ajouterDocument(id, requete));
    }

    @GetMapping("/demandes")
    @PreAuthorize(GESTION)
    public List<AdministrateurPublicDtos.DemandeReponse> listerDemandes(
            @RequestParam(required = false) StatutDemandeAdminPublic statut) {
        return administrateurService.listerDemandes(statut);
    }

    @GetMapping("/demandes/{id}")
    @PreAuthorize(GESTION)
    public AdministrateurPublicDtos.DemandeReponse consulter(@PathVariable Long id) {
        return administrateurService.consulter(id);
    }

    @GetMapping("/demandes/{id}/documents")
    @PreAuthorize(GESTION)
    public List<AdministrateurPublicDtos.DocumentDemandeReponse> listerDocuments(@PathVariable Long id) {
        return administrateurService.listerDocuments(id);
    }

    @PostMapping("/demandes/{id}/verifications")
    @PreAuthorize(GESTION)
    public AdministrateurPublicDtos.DemandeReponse verifier(
            @PathVariable Long id,
            @Valid @RequestBody AdministrateurPublicDtos.VerificationRequete requete) {
        return administrateurService.verifier(id, requete);
    }

    @PostMapping("/demandes/{id}/decisions")
    @PreAuthorize("hasRole('SUPER_ADMINISTRATEUR')")
    public AdministrateurPublicDtos.DemandeReponse decider(
            @PathVariable Long id,
            @Valid @RequestBody AdministrateurPublicDtos.DecisionRequete requete) {
        return administrateurService.decider(id, requete);
    }

    @GetMapping("/moi")
    @PreAuthorize("hasRole('PUBLIC_AGENT')")
    public AdministrateurPublicDtos.ProfilReponse profilCourant() {
        return administrateurService.profilCourant();
    }

    @PutMapping("/moi")
    @PreAuthorize("hasRole('PUBLIC_AGENT')")
    public AdministrateurPublicDtos.ProfilReponse mettreAJourProfil(
            @Valid @RequestBody AdministrateurPublicDtos.ProfilRequete requete) {
        return administrateurService.mettreAJourProfil(requete);
    }

    @GetMapping("/profils")
    @PreAuthorize(GESTION)
    public List<AdministrateurPublicDtos.ProfilReponse> listerProfils(
            @RequestParam(required = false) Long institutionId) {
        return administrateurService.listerProfils(institutionId);
    }
}
