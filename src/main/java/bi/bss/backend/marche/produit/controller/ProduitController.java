package bi.bss.backend.marche.produit.controller;

import bi.bss.backend.marche.produit.dto.request.CreerProduitRequest;
import bi.bss.backend.marche.produit.dto.request.MettreAJourProduitRequest;
import bi.bss.backend.marche.produit.dto.response.ProduitResponse;
import bi.bss.backend.marche.produit.service.ProduitService;
import bi.bss.backend.securite.security.UtilisateurPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@RestController
@RequestMapping("/api/marche/produits")
@RequiredArgsConstructor
@Tag(name = "Marché - Produits", description = "Produits du marché: liste publique, CRUD vendeur, publication.")
public class ProduitController {

    private final ProduitService produitService;

    @Operation(summary = "Lister les produits publiés (public)")
    @GetMapping
    public Page<ProduitResponse> listerPublies(Pageable pageable) {
        return produitService.listerPublies(pageable);
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('CITOYEN','ENTREPRISE')")
    public Page<ProduitResponse> mesProduits(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            Pageable pageable
    ) {
        return produitService.mesProduits(principal.getId(), pageable);
    }

    @GetMapping("/reference/{reference}")
    public ProduitResponse obtenir(@PathVariable UUID reference) {
        return produitService.obtenirParReference(reference);
    }

    @Operation(summary = "Détail produit par ID")
    @GetMapping("/{id}")
    public ProduitResponse obtenirParId(@PathVariable Long id) {
        return produitService.obtenirParId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('CITOYEN','ENTREPRISE')")
    public ProduitResponse creer(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @Valid @RequestBody CreerProduitRequest request
    ) {
        return produitService.creer(principal.getId(), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('CITOYEN','ENTREPRISE')")
    public ProduitResponse mettreAJour(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody MettreAJourProduitRequest request
    ) {
        return produitService.mettreAJour(principal.getId(), id, request);
    }

    @PostMapping("/{id}/publier")
    @PreAuthorize("hasAnyRole('CITOYEN','ENTREPRISE')")
    public ProduitResponse publier(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @PathVariable Long id
    ) {
        return produitService.publier(principal.getId(), id);
    }

    @PatchMapping("/{id}/disponibilite")
    @PreAuthorize("hasAnyRole('CITOYEN','ENTREPRISE')")
    public ProduitResponse modifierDisponibilite(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @PathVariable Long id,
            @RequestParam boolean disponible
    ) {
        return produitService.modifierDisponibilite(principal.getId(), id, disponible);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('CITOYEN','ENTREPRISE')")
    public void supprimer(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @PathVariable Long id
    ) {
        produitService.supprimerLogiquement(principal.getId(), id);
    }
}
