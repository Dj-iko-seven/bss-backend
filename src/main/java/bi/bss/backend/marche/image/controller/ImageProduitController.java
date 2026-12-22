package bi.bss.backend.marche.image.controller;

import bi.bss.backend.marche.image.dto.AjouterImageProduitRequest;
import bi.bss.backend.marche.image.dto.ImageProduitResponse;
import bi.bss.backend.marche.image.service.ImageProduitService;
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
@Tag(name = "Marche - Images produits", description = "Gestion des images de produits.")
@RestController
@RequestMapping("/api/marche/produits/{produitId}/images")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class ImageProduitController {

    private final ImageProduitService service;

    @GetMapping
    public List<ImageProduitResponse> lister(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @PathVariable Long produitId
    ) {
        return service.lister(principal.getId(), produitId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ImageProduitResponse ajouter(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @PathVariable Long produitId,
            @Valid @RequestBody AjouterImageProduitRequest request
    ) {
        return service.ajouter(principal.getId(), produitId, request);
    }

    @DeleteMapping("/{imageId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(
            @AuthenticationPrincipal UtilisateurPrincipal principal,
            @PathVariable Long produitId,
            @PathVariable Long imageId
    ) {
        service.supprimer(principal.getId(), produitId, imageId);
    }
}
