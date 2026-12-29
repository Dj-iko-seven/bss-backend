package bi.bss.backend.geographie.controller;

import bi.bss.backend.common.exception.RegleMetierException;
import bi.bss.backend.geographie.dto.GeographieDtos;
import bi.bss.backend.geographie.service.GeographieService;
import io.swagger.v3.oas.annotations.Operation;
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
@Tag(name = "Geographie", description = "Referentiel geographique administratif du Burundi : provinces, communes, zones, collines et localisations.")
@RestController
@RequestMapping("/api")
public class GeographieController {

    private final GeographieService geographieService;

    public GeographieController(GeographieService geographieService) {
        this.geographieService = geographieService;
    }

    @Operation(summary = "Lister les provinces du Burundi", description = "Liste complete et triee des 5 provinces du Burundi (countryCode = BI). Acces public.")
    @GetMapping("/geo/provinces")
    public List<GeographieDtos.ProvinceReponse> geoProvinces() {
        return geographieService.listerProvinces();
    }

    @Operation(summary = "Lister les communes d'une province", description = "Retourne uniquement les communes rattachees a provinceId (404 si la province n'existe pas).")
    @GetMapping("/geo/provinces/{provinceId}/communes")
    public List<GeographieDtos.CommuneReponse> geoCommunesParProvince(@PathVariable Long provinceId) {
        return geographieService.listerCommunes(provinceId);
    }

    @Operation(summary = "Lister les communes filtrees par province", description = "Variante avec query param provinceId (404 si la province n'existe pas).")
    @GetMapping("/geo/communes")
    public List<GeographieDtos.CommuneReponse> geoCommunes(@RequestParam(required = false) Long provinceId) {
        if (provinceId == null) {
            throw new RegleMetierException("Le parametre provinceId est requis pour filtrer les communes");
        }
        return geographieService.listerCommunes(provinceId);
    }

    @Operation(summary = "Lister les zones d'une commune", description = "Retourne uniquement les zones rattachees a communeId (404 si la commune n'existe pas).")
    @GetMapping("/geo/communes/{communeId}/zones")
    public List<GeographieDtos.ZoneReponse> geoZonesParCommune(@PathVariable Long communeId) {
        return geographieService.listerZones(communeId);
    }

    @Operation(summary = "Lister les zones filtrees par commune", description = "Variante avec query param communeId (404 si la commune n'existe pas).")
    @GetMapping("/geo/zones")
    public List<GeographieDtos.ZoneReponse> geoZones(@RequestParam(required = false) Long communeId) {
        if (communeId == null) {
            throw new RegleMetierException("Le parametre communeId est requis pour filtrer les zones");
        }
        return geographieService.listerZones(communeId);
    }

    @Operation(summary = "Lister les collines d'une zone", description = "Retourne uniquement les collines/quartiers rattaches a zoneId (404 si la zone n'existe pas).")
    @GetMapping("/geo/zones/{zoneId}/collines")
    public List<GeographieDtos.CollineReponse> geoCollinesParZone(@PathVariable Long zoneId) {
        return geographieService.listerCollines(zoneId);
    }

    @Operation(summary = "Lister les collines filtrees par zone", description = "Variante avec query param zoneId (404 si la zone n'existe pas).")
    @GetMapping("/geo/collines")
    public List<GeographieDtos.CollineReponse> geoCollines(@RequestParam(required = false) Long zoneId) {
        if (zoneId == null) {
            throw new RegleMetierException("Le parametre zoneId est requis pour filtrer les collines");
        }
        return geographieService.listerCollines(zoneId);
    }

    @Operation(summary = "Rechercher dans le referentiel du Burundi", description = "Recherche insensible a la casse et aux accents, bornee au Burundi, limitée a 50 resultats.")
    @GetMapping("/geo/search")
    public List<GeographieDtos.RechercheReponse> geoRechercher(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) GeographieDtos.NiveauRecherche level) {
        return geographieService.rechercher(q, level);
    }

    @Operation(summary = "Lister les localisations du Burundi", description = "Filtre optionnel par communeId.")
    @GetMapping("/geo/localisations")
    public List<GeographieDtos.LocalisationReponse> geoLocalisations(
            @RequestParam(required = false) Long communeId) {
        return geographieService.listerLocalisations(communeId);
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
