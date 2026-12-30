package bi.bss.backend.institution.controller;

import bi.bss.backend.institution.dto.CreateInstitutionRequest;
import bi.bss.backend.institution.dto.InstitutionLegereResponse;
import bi.bss.backend.institution.dto.InstitutionReferentielResponse;
import bi.bss.backend.institution.dto.InstitutionResponse;
import bi.bss.backend.institution.dto.UpdateInstitutionRequest;
import bi.bss.backend.institution.service.InstitutionGestionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
import java.util.UUID;

@Tag(name = "Institutions (administration)", description = "Gestion des institutions par le super administrateur.")
@RestController
@RequestMapping("/api")
public class InstitutionAdminController {

    private static final String SUPER_ADMIN = "hasRole('SUPER_ADMIN')";

    private final InstitutionGestionService institutionGestionService;

    public InstitutionAdminController(InstitutionGestionService institutionGestionService) {
        this.institutionGestionService = institutionGestionService;
    }

    @PostMapping("/admin/institutions")
    @PreAuthorize(SUPER_ADMIN)
    public ResponseEntity<InstitutionResponse> creer(
            @Valid @RequestBody CreateInstitutionRequest requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(institutionGestionService.creer(requete));
    }

    @GetMapping("/admin/institutions")
    @PreAuthorize(SUPER_ADMIN)
    public Page<InstitutionResponse> lister(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return institutionGestionService.lister(status, search, pageable);
    }

    @PutMapping("/admin/institutions/{id}")
    @PreAuthorize(SUPER_ADMIN)
    public InstitutionResponse modifier(@PathVariable UUID id,
                                        @Valid @RequestBody UpdateInstitutionRequest requete) {
        return institutionGestionService.modifier(id, requete);
    }

    @GetMapping("/institutions")
    public List<InstitutionLegereResponse> listerActives() {
        return institutionGestionService.listerLegeresActives();
    }

    @GetMapping("/public/institutions/referentiel")
    public List<InstitutionReferentielResponse> listerReferentiel() {
        return institutionGestionService.listerReferentielBurundi();
    }
}
