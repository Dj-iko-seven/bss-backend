package bi.bss.backend.geolocalisation.controller;

import bi.bss.backend.geographie.entity.Commune;
import bi.bss.backend.geographie.entity.Province;
import bi.bss.backend.geographie.repository.CommuneRepository;
import bi.bss.backend.geographie.repository.ProvinceRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/geolocalisation")
@RequiredArgsConstructor
@Tag(name = "Géolocalisation", description = "Provinces et communes (référentiel).")
public class GeolocalisationController {

    private final ProvinceRepository provinceRepository;
    private final CommuneRepository communeRepository;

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
}
