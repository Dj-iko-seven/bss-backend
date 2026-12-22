package bi.bss.backend.securite.controller;

import bi.bss.backend.common.dto.MessageResponse;
import bi.bss.backend.enums.StatutCompte;
import bi.bss.backend.securite.dto.AuthDtos;
import bi.bss.backend.securite.security.SecuriteUtils;
import bi.bss.backend.securite.service.CompteAdminService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Securite - Utilisateurs", description = "Gestion des utilisateurs.")
@RestController
@RequestMapping("/api/utilisateurs")
public class UtilisateurController {

    private final CompteAdminService compteAdminService;

    public UtilisateurController(CompteAdminService compteAdminService) {
        this.compteAdminService = compteAdminService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('UTILISATEUR_CONSULTER')")
    public List<AuthDtos.UtilisateurReponse> lister(@RequestParam(required = false) StatutCompte statut,
                                                    @RequestParam(required = false) String recherche) {
        return compteAdminService.lister(statut, recherche);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('UTILISATEUR_CONSULTER')")
    public AuthDtos.UtilisateurReponse consulter(@PathVariable Long id) {
        return compteAdminService.consulter(id);
    }

    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasAuthority('UTILISATEUR_SUSPENDRE')")
    public AuthDtos.UtilisateurReponse changerStatut(@PathVariable Long id,
                                                     @Valid @RequestBody AuthDtos.StatutCompteRequete requete) {
        return compteAdminService.changerStatut(id, requete.statut());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('UTILISATEUR_MODIFIER')")
    public MessageResponse supprimer(@PathVariable Long id) {
        compteAdminService.supprimer(id, SecuriteUtils.utilisateurId());
        return new MessageResponse("Compte supprime");
    }
}
