package bi.bss.backend.geographie.service;

import bi.bss.backend.common.exception.RegleMetierException;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.geographie.dto.GeographieDtos;
import bi.bss.backend.geographie.entity.Colline;
import bi.bss.backend.geographie.entity.Commune;
import bi.bss.backend.geographie.entity.Province;
import bi.bss.backend.geographie.entity.Zone;
import bi.bss.backend.geographie.repository.CollineRepository;
import bi.bss.backend.geographie.repository.CommuneRepository;
import bi.bss.backend.geographie.repository.ProvinceRepository;
import bi.bss.backend.geographie.repository.ZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GeographieValidationService {

    private final ProvinceRepository provinceRepository;
    private final CommuneRepository communeRepository;
    private final ZoneRepository zoneRepository;
    private final CollineRepository collineRepository;

    public GeographieValidationService(ProvinceRepository provinceRepository,
                                       CommuneRepository communeRepository,
                                       ZoneRepository zoneRepository,
                                       CollineRepository collineRepository) {
        this.provinceRepository = provinceRepository;
        this.communeRepository = communeRepository;
        this.zoneRepository = zoneRepository;
        this.collineRepository = collineRepository;
    }

    public record ChaineHierarchique(Province province, Commune commune, Zone zone, Colline colline) {
    }

    @Transactional(readOnly = true)
    public ChaineHierarchique resoudre(Long provinceId, Long communeId, Long zoneId, Long collineId) {
        Province province = null;
        Commune commune = null;
        Zone zone = null;
        Colline colline = null;

        if (provinceId != null) {
            province = provinceRepository.findById(provinceId)
                    .orElseThrow(() -> new RessourceNotFoundException("Province", provinceId));
            verifierPays(province.getPays());
        }
        if (communeId != null) {
            if (province == null) {
                throw new RegleMetierException(
                        "Hierarchie geographique incoherente : la province est requise pour la commune "
                                + communeId + " (Burundi uniquement)");
            }
            commune = communeRepository.findById(communeId)
                    .orElseThrow(() -> new RessourceNotFoundException("Commune", communeId));
            verifierPays(commune.getPays());
            if (!province.getId().equals(commune.getProvince().getId())) {
                throw new RegleMetierException(
                        "Hierarchie geographique incoherente : la commune " + commune.getNom()
                                + " (" + communeId + ") n'appartient pas a la province " + province.getNom()
                                + " (" + provinceId + ")");
            }
        }
        if (zoneId != null) {
            if (commune == null) {
                throw new RegleMetierException(
                        "Hierarchie geographique incoherente : la commune est requise pour la zone "
                                + zoneId + " (Burundi uniquement)");
            }
            zone = zoneRepository.findById(zoneId)
                    .orElseThrow(() -> new RessourceNotFoundException("Zone", zoneId));
            verifierPays(zone.getPays());
            if (!commune.getId().equals(zone.getCommune().getId())) {
                throw new RegleMetierException(
                        "Hierarchie geographique incoherente : la zone " + zone.getNom()
                                + " (" + zoneId + ") n'appartient pas a la commune " + commune.getNom()
                                + " (" + communeId + ")");
            }
        }
        if (collineId != null) {
            if (zone == null) {
                throw new RegleMetierException(
                        "Hierarchie geographique incoherente : la zone est requise pour la colline "
                                + collineId + " (Burundi uniquement)");
            }
            colline = collineRepository.findById(collineId)
                    .orElseThrow(() -> new RessourceNotFoundException("Colline", collineId));
            verifierPays(colline.getPays());
            if (!zone.getId().equals(colline.getZone().getId())) {
                throw new RegleMetierException(
                        "Hierarchie geographique incoherente : la colline " + colline.getNom()
                                + " (" + collineId + ") n'appartient pas a la zone " + zone.getNom()
                                + " (" + zoneId + ")");
            }
        }
        return new ChaineHierarchique(province, commune, zone, colline);
    }

    public void verifierPays(String pays) {
        if (!GeographieDtos.PAYS_BURUNDI.equals(pays)) {
            throw new RegleMetierException("Seul le Burundi (pays = BI) est autorise dans le referentiel geographique");
        }
    }

    public void verifierPaysFacultatif(String pays) {
        if (pays != null) {
            verifierPays(pays);
        }
    }
}
