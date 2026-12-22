package bi.bss.backend.profil.controller;

import bi.bss.backend.profil.dto.CitoyenDtos;
import bi.bss.backend.profil.service.CitoyenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Profils - Specialites", description = "Gestion des specialites.")
@RestController
@RequestMapping("/api")
public class SpecialiteController {

    private final CitoyenService citoyenService;

    public SpecialiteController(CitoyenService citoyenService) {
        this.citoyenService = citoyenService;
    }

    @GetMapping("/public/specialites")
    public List<CitoyenDtos.SpecialiteProfessionnelleReponse> lister() {
        return citoyenService.listerSpecialitesProfessionnelles();
    }

    @PostMapping("/specialites")
    @PreAuthorize("hasRole('SUPER_ADMINISTRATEUR')")
    public ResponseEntity<CitoyenDtos.SpecialiteProfessionnelleReponse> creer(
            @Valid @RequestBody CitoyenDtos.SpecialiteProfessionnelleRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(citoyenService.creerSpecialiteProfessionnelle(requete));
    }
}
