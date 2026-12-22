package bi.bss.backend.marche.favori.controller;

import bi.bss.backend.marche.favori.dto.AjouterFavoriRequest;
import bi.bss.backend.marche.favori.entity.FavoriProduit;
import bi.bss.backend.marche.favori.service.FavoriProduitService;
import bi.bss.backend.securite.security.UtilisateurPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Marche - Favoris", description = "Favoris produits du marche.")
@RestController
@RequestMapping("/api/marche/favoris")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class FavoriProduitController {

    private final FavoriProduitService service;

    @GetMapping
    public List<FavoriProduit> lister(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return service.lister(principal.getId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ajouter(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @Valid @RequestBody AjouterFavoriRequest request
    ) {
        service.ajouter(principal.getId(), request.produitId());
    }

    @DeleteMapping("/produit/{produitId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retirer(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @PathVariable Long produitId
    ) {
        service.retirer(principal.getId(), produitId);
    }
}
