package bi.bss.backend.geographie.controller;

import bi.bss.backend.geographie.dto.GeographieDtos;
import bi.bss.backend.geographie.service.GeographieService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Geographie", description = "Provinces, communes, zones, collines et localisations.")
@RestController
@RequestMapping("/api")
public class GeographieController {

    private final GeographieService geographieService;

    public GeographieController(GeographieService geographieService) {
        this.geographieService = geographieService;
    }

    @GetMapping("/public/geographie/provinces")
    public List<GeographieDtos.ProvinceReponse> provinces() {
        return geographieService.listerProvinces();
    }

    @GetMapping("/public/geographie/provinces/{id}/communes")
    public List<GeographieDtos.CommuneReponse> communes(@PathVariable Long id) {
        return geographieService.listerCommunes(id);
    }

    @GetMapping("/public/geographie/communes/{id}/zones")
    public List<GeographieDtos.ZoneReponse> zones(@PathVariable Long id) {
        return geographieService.listerZones(id);
    }

    @GetMapping("/public/geographie/zones/{id}/collines")
    public List<GeographieDtos.CollineReponse> collines(@PathVariable Long id) {
        return geographieService.listerCollines(id);
    }

    @GetMapping("/public/geographie/localisations")
    public List<GeographieDtos.LocalisationReponse> localisations(
            @RequestParam(required = false) Long communeId) {
        return geographieService.listerLocalisations(communeId);
    }

    @PostMapping("/geographie/provinces")
    @PreAuthorize("hasRole('SUPER_ADMINISTRATEUR')")
    public ResponseEntity<GeographieDtos.ProvinceReponse> creerProvince(
            @Valid @RequestBody GeographieDtos.ProvinceRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(geographieService.creerProvince(requete));
    }

    @PostMapping("/geographie/communes")
    @PreAuthorize("hasRole('SUPER_ADMINISTRATEUR')")
    public ResponseEntity<GeographieDtos.CommuneReponse> creerCommune(
            @Valid @RequestBody GeographieDtos.CommuneRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(geographieService.creerCommune(requete));
    }

    @PostMapping("/geographie/zones")
    @PreAuthorize("hasRole('SUPER_ADMINISTRATEUR')")
    public ResponseEntity<GeographieDtos.ZoneReponse> creerZone(
            @Valid @RequestBody GeographieDtos.ZoneRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(geographieService.creerZone(requete));
    }

    @PostMapping("/geographie/collines")
    @PreAuthorize("hasRole('SUPER_ADMINISTRATEUR')")
    public ResponseEntity<GeographieDtos.CollineReponse> creerColline(
            @Valid @RequestBody GeographieDtos.CollineRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(geographieService.creerColline(requete));
    }

    @PostMapping("/geographie/localisations")
    @PreAuthorize("hasAnyRole('SUPER_ADMINISTRATEUR','PUBLIC_AGENT')")
    public ResponseEntity<GeographieDtos.LocalisationReponse> creerLocalisation(
            @Valid @RequestBody GeographieDtos.LocalisationRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(geographieService.creerLocalisation(requete));
    }
}
