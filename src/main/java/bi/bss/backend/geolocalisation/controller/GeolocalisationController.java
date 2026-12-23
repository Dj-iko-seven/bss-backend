package bi.bss.backend.geolocalisation.controller;

import bi.bss.backend.geographie.entity.Commune;
import bi.bss.backend.geographie.entity.Province;
import bi.bss.backend.geographie.repository.CommuneRepository;
import bi.bss.backend.geographie.repository.ProvinceRepository;
import bi.bss.backend.enums.StatutInstitution;
import bi.bss.backend.enums.StatutServicePublic;
import bi.bss.backend.enums.StatutVerificationEntreprise;
import bi.bss.backend.institution.entity.InstitutionPublique;
import bi.bss.backend.institution.repository.InstitutionPubliqueRepository;
import bi.bss.backend.geographie.entity.Localisation;
import bi.bss.backend.profil.entity.ProfilEntreprise;
import bi.bss.backend.profil.repository.ProfilEntrepriseRepository;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.service.entity.ServicePublic;
import bi.bss.backend.service.repository.ServicePublicRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/geolocalisation")
@RequiredArgsConstructor
@Tag(name = "Géolocalisation", description = "Provinces et communes (référentiel).")
public class GeolocalisationController {

    private final ProvinceRepository provinceRepository;
    private final CommuneRepository communeRepository;
    private final InstitutionPubliqueRepository institutionRepository;
    private final ProfilEntrepriseRepository entrepriseRepository;
    private final ServicePublicRepository servicePublicRepository;

    @Operation(summary = "Lister les provinces")
    @GetMapping("/provinces")
    public List<Province> listerProvinces() {
        return provinceRepository.findAll();
    }

    @Operation(summary = "Lister les communes (optionnel: filtrer par provinceId)")
    @GetMapping("/communes")
    public List<Commune> listerCommunes(@RequestParam(required = false) Long provinceId) {
        if (provinceId != null) {
            return communeRepository.findByProvinceId(provinceId);
        }
        return communeRepository.findAll();
    }

    @Operation(summary = "Lister les établissements géolocalisés")
    @GetMapping("/etablissements")
    public List<EtablissementResponse> etablissements() {
        return institutionRepository.findByStatut(StatutInstitution.ACTIF).stream()
                .filter(institution -> institution.getLocalisation() != null)
                .map(this::mapperEtablissement)
                .toList();
    }

    @Operation(summary = "Consulter un établissement géolocalisé")
    @GetMapping("/etablissements/{id}")
    public EtablissementResponse etablissement(@PathVariable Long id) {
        InstitutionPublique institution = institutionRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Établissement", id));
        if (institution.getLocalisation() == null) {
            throw new RessourceNotFoundException("Établissement sans géolocalisation", id);
        }
        return mapperEtablissement(institution);
    }

    @Operation(summary = "Lister les administrations publiques géolocalisées")
    @GetMapping("/administrations")
    public List<EtablissementResponse> administrations() {
        return etablissements();
    }

    @Operation(summary = "Lister les entreprises vérifiées géolocalisées")
    @GetMapping("/entreprises")
    public List<EtablissementResponse> entreprises() {
        return entrepriseRepository.findByStatutVerification(StatutVerificationEntreprise.VERIFIEE).stream()
                .filter(entreprise -> entreprise.getLocalisation() != null)
                .map(this::mapperEntreprise)
                .toList();
    }

    @Operation(summary = "Rechercher les établissements proches d'une position")
    @GetMapping("/proches")
    public List<EtablissementResponse> proches(
            @RequestParam BigDecimal latitude,
            @RequestParam BigDecimal longitude,
            @RequestParam(defaultValue = "10") BigDecimal rayonKm,
            @RequestParam(required = false) Long provinceId,
            @RequestParam(required = false) Long communeId) {
        if (latitude == null || longitude == null || rayonKm == null
                || latitude.compareTo(BigDecimal.valueOf(-90)) < 0
                || latitude.compareTo(BigDecimal.valueOf(90)) > 0
                || longitude.compareTo(BigDecimal.valueOf(-180)) < 0
                || longitude.compareTo(BigDecimal.valueOf(180)) > 0
                || rayonKm.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Position ou rayon invalide");
        }

        List<EtablissementResponse> etablissements = new ArrayList<>(etablissements());
        etablissements.addAll(entreprises());
        return etablissements.stream()
                .filter(item -> provinceId == null || provinceId.equals(item.provinceId()))
                .filter(item -> communeId == null || communeId.equals(item.communeId()))
                .filter(item -> item.latitude() != null && item.longitude() != null)
                .filter(item -> distanceKm(latitude, longitude, item.latitude(), item.longitude()) <= rayonKm.doubleValue())
                .toList();
    }

    @Operation(summary = "Lister les services géolocalisés")
    @GetMapping("/services")
    public List<ServiceGeolocaliseResponse> services(
            @RequestParam(required = false) Long categorieId,
            @RequestParam(required = false) Long provinceId,
            @RequestParam(required = false) Long communeId) {
        return servicePublicRepository.findByStatut(StatutServicePublic.PUBLIE).stream()
                .filter(service -> !Boolean.TRUE.equals(service.getEstSupprime()))
                .filter(service -> categorieId == null
                        || (service.getCategorie() != null && categorieId.equals(service.getCategorie().getId())))
                .filter(service -> service.getLocalisation() != null)
                .filter(service -> provinceId == null
                        || (service.getLocalisation().getProvince() != null
                        && provinceId.equals(service.getLocalisation().getProvince().getId())))
                .filter(service -> communeId == null
                        || (service.getLocalisation().getCommune() != null
                        && communeId.equals(service.getLocalisation().getCommune().getId())))
                .map(this::mapperService)
                .toList();
    }

    private EtablissementResponse mapperEtablissement(InstitutionPublique institution) {
        Localisation localisation = institution.getLocalisation();
        return new EtablissementResponse(
                institution.getId(), "ADMINISTRATION", institution.getNomOfficiel(),
                institution.getTelephone(), institution.getAdresseEmail(),
                localisation.getLatitude(), localisation.getLongitude(),
                localisation.getProvince() == null ? null : localisation.getProvince().getId(),
                localisation.getCommune() == null ? null : localisation.getCommune().getId());
    }

    private EtablissementResponse mapperEntreprise(ProfilEntreprise entreprise) {
        Localisation localisation = entreprise.getLocalisation();
        return new EtablissementResponse(
                entreprise.getId(), "ENTREPRISE",
                entreprise.getNomCommercial() != null ? entreprise.getNomCommercial() : entreprise.getNomOfficiel(),
                entreprise.getTelephoneEntreprise(), entreprise.getEmailEntreprise(),
                localisation.getLatitude(), localisation.getLongitude(),
                localisation.getProvince() == null ? null : localisation.getProvince().getId(),
                localisation.getCommune() == null ? null : localisation.getCommune().getId());
    }

    private ServiceGeolocaliseResponse mapperService(ServicePublic service) {
        Localisation localisation = service.getLocalisation();
        return new ServiceGeolocaliseResponse(
                service.getId(),
                service.getNom(),
                service.getDescription(),
                service.getCategorie() == null ? null : service.getCategorie().getId(),
                service.getCategorie() == null ? null : service.getCategorie().getLibelle(),
                localisation.getLatitude(),
                localisation.getLongitude(),
                localisation.getProvince() == null ? null : localisation.getProvince().getId(),
                localisation.getCommune() == null ? null : localisation.getCommune().getId(),
                service.getLienOfficiel());
    }

    private double distanceKm(BigDecimal latitude1, BigDecimal longitude1, BigDecimal latitude2, BigDecimal longitude2) {
        double lat1 = Math.toRadians(latitude1.doubleValue());
        double lat2 = Math.toRadians(latitude2.doubleValue());
        double deltaLat = lat2 - lat1;
        double deltaLon = Math.toRadians(longitude2.doubleValue() - longitude1.doubleValue());
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        return 6371.0 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    public record EtablissementResponse(
            Long id,
            String type,
            String nom,
            String telephone,
            String email,
            BigDecimal latitude,
            BigDecimal longitude,
            Long provinceId,
            Long communeId) {
    }

    public record ServiceGeolocaliseResponse(
            Long id,
            String nom,
            String description,
            Long categorieId,
            String categorie,
            BigDecimal latitude,
            BigDecimal longitude,
            Long provinceId,
            Long communeId,
            String lienOfficiel) {
    }
}
