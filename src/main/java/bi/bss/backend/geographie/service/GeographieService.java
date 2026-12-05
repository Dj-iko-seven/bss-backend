package bi.bss.backend.geographie.service;

import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.geographie.dto.GeographieDtos;
import bi.bss.backend.geographie.entity.Colline;
import bi.bss.backend.geographie.entity.Commune;
import bi.bss.backend.geographie.entity.Localisation;
import bi.bss.backend.geographie.entity.Province;
import bi.bss.backend.geographie.entity.Zone;
import bi.bss.backend.geographie.repository.CollineRepository;
import bi.bss.backend.geographie.repository.CommuneRepository;
import bi.bss.backend.geographie.repository.LocalisationRepository;
import bi.bss.backend.geographie.repository.ProvinceRepository;
import bi.bss.backend.geographie.repository.ZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GeographieService {

    private final ProvinceRepository provinceRepository;
    private final CommuneRepository communeRepository;
    private final ZoneRepository zoneRepository;
    private final CollineRepository collineRepository;
    private final LocalisationRepository localisationRepository;

    public GeographieService(ProvinceRepository provinceRepository,
                             CommuneRepository communeRepository,
                             ZoneRepository zoneRepository,
                             CollineRepository collineRepository,
                             LocalisationRepository localisationRepository) {
        this.provinceRepository = provinceRepository;
        this.communeRepository = communeRepository;
        this.zoneRepository = zoneRepository;
        this.collineRepository = collineRepository;
        this.localisationRepository = localisationRepository;
    }

    @Transactional(readOnly = true)
    public List<GeographieDtos.ProvinceReponse> listerProvinces() {
        return provinceRepository.findAll().stream()
                .map(province -> new GeographieDtos.ProvinceReponse(province.getId(), province.getCode(),
                        province.getNom()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GeographieDtos.CommuneReponse> listerCommunes(Long provinceId) {
        return communeRepository.findByProvinceId(provinceId).stream()
                .map(commune -> new GeographieDtos.CommuneReponse(commune.getId(),
                        commune.getProvince().getId(), commune.getCode(), commune.getNom()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GeographieDtos.ZoneReponse> listerZones(Long communeId) {
        return zoneRepository.findByCommuneId(communeId).stream()
                .map(zone -> new GeographieDtos.ZoneReponse(zone.getId(), zone.getCommune().getId(),
                        zone.getCode(), zone.getNom()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GeographieDtos.CollineReponse> listerCollines(Long zoneId) {
        return collineRepository.findByZoneId(zoneId).stream()
                .map(colline -> new GeographieDtos.CollineReponse(colline.getId(), colline.getZone().getId(),
                        colline.getCode(), colline.getNom()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GeographieDtos.LocalisationReponse> listerLocalisations(Long communeId) {
        List<Localisation> localisations = communeId == null
                ? localisationRepository.findAll()
                : localisationRepository.findByCommuneId(communeId);
        return localisations.stream().map(this::mapperLocalisation).toList();
    }

    @Transactional
    public GeographieDtos.ProvinceReponse creerProvince(GeographieDtos.ProvinceRequete requete) {
        Province province = new Province();
        province.setCode(requete.code());
        province.setNom(requete.nom());
        province = provinceRepository.save(province);
        return new GeographieDtos.ProvinceReponse(province.getId(), province.getCode(), province.getNom());
    }

    @Transactional
    public GeographieDtos.CommuneReponse creerCommune(GeographieDtos.CommuneRequete requete) {
        Province province = provinceRepository.findById(requete.provinceId())
                .orElseThrow(() -> new RessourceNotFoundException("Province", requete.provinceId()));
        Commune commune = new Commune();
        commune.setProvince(province);
        commune.setCode(requete.code());
        commune.setNom(requete.nom());
        commune = communeRepository.save(commune);
        return new GeographieDtos.CommuneReponse(commune.getId(), province.getId(), commune.getCode(),
                commune.getNom());
    }

    @Transactional
    public GeographieDtos.ZoneReponse creerZone(GeographieDtos.ZoneRequete requete) {
        Commune commune = communeRepository.findById(requete.communeId())
                .orElseThrow(() -> new RessourceNotFoundException("Commune", requete.communeId()));
        Zone zone = new Zone();
        zone.setCommune(commune);
        zone.setCode(requete.code());
        zone.setNom(requete.nom());
        zone = zoneRepository.save(zone);
        return new GeographieDtos.ZoneReponse(zone.getId(), commune.getId(), zone.getCode(), zone.getNom());
    }

    @Transactional
    public GeographieDtos.CollineReponse creerColline(GeographieDtos.CollineRequete requete) {
        Zone zone = zoneRepository.findById(requete.zoneId())
                .orElseThrow(() -> new RessourceNotFoundException("Zone", requete.zoneId()));
        Colline colline = new Colline();
        colline.setZone(zone);
        colline.setCode(requete.code());
        colline.setNom(requete.nom());
        colline = collineRepository.save(colline);
        return new GeographieDtos.CollineReponse(colline.getId(), zone.getId(), colline.getCode(),
                colline.getNom());
    }

    @Transactional
    public GeographieDtos.LocalisationReponse creerLocalisation(GeographieDtos.LocalisationRequete requete) {
        Province province = provinceRepository.findById(requete.provinceId())
                .orElseThrow(() -> new RessourceNotFoundException("Province", requete.provinceId()));
        Commune commune = communeRepository.findById(requete.communeId())
                .orElseThrow(() -> new RessourceNotFoundException("Commune", requete.communeId()));
        Localisation localisation = new Localisation();
        localisation.setProvince(province);
        localisation.setCommune(commune);
        localisation.setZone(requete.zoneId() == null ? null : zoneRepository.findById(requete.zoneId())
                .orElseThrow(() -> new RessourceNotFoundException("Zone", requete.zoneId())));
        localisation.setColline(requete.collineId() == null ? null
                : collineRepository.findById(requete.collineId())
                .orElseThrow(() -> new RessourceNotFoundException("Colline", requete.collineId())));
        localisation.setAdresse(requete.adresse());
        localisation.setComplementAdresse(requete.complementAdresse());
        localisation.setLatitude(requete.latitude());
        localisation.setLongitude(requete.longitude());
        localisation = localisationRepository.save(localisation);
        return mapperLocalisation(localisation);
    }

    private GeographieDtos.LocalisationReponse mapperLocalisation(Localisation localisation) {
        return new GeographieDtos.LocalisationReponse(
                localisation.getId(),
                localisation.getProvince().getId(),
                localisation.getCommune().getId(),
                localisation.getZone() == null ? null : localisation.getZone().getId(),
                localisation.getColline() == null ? null : localisation.getColline().getId(),
                localisation.getAdresse(),
                localisation.getComplementAdresse(),
                localisation.getLatitude(),
                localisation.getLongitude()
        );
    }
}
