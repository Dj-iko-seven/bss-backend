package bi.bss.backend.marche.categorie.controller;

import bi.bss.backend.marche.categorie.dto.request.CreerCategorieProduitRequest;
import bi.bss.backend.marche.categorie.dto.response.CategorieProduitResponse;
import bi.bss.backend.marche.categorie.service.CategorieProduitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Marche - Categories", description = "Categories de produits du marche.")
@RestController
@RequestMapping("/api/marche/categories")
@RequiredArgsConstructor
public class CategorieProduitController {

    private final CategorieProduitService service;

    @GetMapping
    public List<CategorieProduitResponse> lister() {
        return service.listerActives();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMINISTRATEUR', 'PUBLIC_AGENT')")
    public CategorieProduitResponse creer(@Valid @RequestBody CreerCategorieProduitRequest request) {
        return service.creer(request);
    }
}
