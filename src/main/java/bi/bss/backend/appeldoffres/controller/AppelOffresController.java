package bi.bss.backend.appeldoffres.controller;

import bi.bss.backend.appeldoffres.dto.AppelOffresResponse;
import bi.bss.backend.appeldoffres.dto.CreerAppelOffresRequest;
import bi.bss.backend.appeldoffres.service.AppelOffresService;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appels-offres")
@RequiredArgsConstructor
@Tag(name = "Appels d'offres", description = "Consultation/creation/publication d'appels d'offres (selon regles metier).")
public class AppelOffresController {

    private final AppelOffresService service;

    @Operation(summary = "Lister appels d'offres publies")
    @GetMapping
    public Page<AppelOffresResponse> lister(Pageable pageable) { return service.listerPublies(pageable); }

    @Operation(summary = "Detail appel d'offres")
    @GetMapping("/{id}")
    public AppelOffresResponse obtenir(@PathVariable Long id) { return service.obtenir(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("isAuthenticated()")
    public AppelOffresResponse creer(@AuthenticationPrincipal UtilisateurPrincipal principal, @Valid @RequestBody CreerAppelOffresRequest request) {
        return service.creer(principal.getId(), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public AppelOffresResponse modifier(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id, @Valid @RequestBody CreerAppelOffresRequest request) {
        return service.modifier(principal.getId(), id, request);
    }

    @PostMapping("/{id}/publier")
    @PreAuthorize("isAuthenticated()")
    public AppelOffresResponse publier(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id) {
        return service.publier(principal.getId(), id);
    }

    @PostMapping("/{id}/archiver")
    @PreAuthorize("isAuthenticated()")
    public void archiver(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id) {
        service.archiver(principal.getId(), id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("isAuthenticated()")
    public void supprimer(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id) {
        service.supprimer(principal.getId(), id);
    }

    @GetMapping("/{id}/documents")
    public List<Map<String, Object>> listerDocuments(@PathVariable Long id) { return service.listerDocuments(id); }

    public record AjoutDocumentRequest(Long documentId, String libelle) {}

    @PostMapping("/{id}/documents")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("isAuthenticated()")
    public Map<String, Object> ajouterDocument(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id, @RequestBody AjoutDocumentRequest req) {
        return service.ajouterDocument(principal.getId(), id, req.documentId(), req.libelle());
    }
}
