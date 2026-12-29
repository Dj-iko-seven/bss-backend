package bi.bss.backend.geographie.service;

import bi.bss.backend.common.exception.RegleMetierException;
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

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.text.Normalizer;

@Service
public class GeographieService {

    private static final int LIMITE_RECHERCHE = 50;
    private static final String PAYS = GeographieDtos.PAYS_BURUNDI;

    private final ProvinceRepository provinceRepository;
    private final CommuneRepository communeRepository;
    private final ZoneRepository zoneRepository;
    private final CollineRepository collineRepository;
    private final LocalisationRepository localisationRepository;
    private final GeographieValidationService validationService;

    public GeographieService(ProvinceRepository provinceRepository,
                             CommuneRepository communeRepository,
                             ZoneRepository zoneRepository,
                             CollineRepository collineRepository,
                             LocalisationRepository localisationRepository,
                             GeographieValidationService validationService) {
        this.provinceRepository = provinceRepository;
        this.communeRepository = communeRepository;
        this.zoneRepository = zoneRepository;
        this.collineRepository = collineRepository;
        this.localisationRepository = localisationRepository;
        this.validationService = validationService;
    }

    @Transactional(readOnly = true)
    public List<GeographieDtos.ProvinceReponse> listerProvinces() {
        List<Province> provinces = provinceRepository.findAll().stream()
                .filter(p -> PAYS.equals(p.getPays()))
                .toList();
        return trierParNom(provinces, Province::getNom).stream()
                .map(province -> new GeographieDtos.ProvinceReponse(province.getId(), province.getCode(),
                        province.getNom(), PAYS))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GeographieDtos.CommuneReponse> listerCommunes(Long provinceId) {
        Province province = provinceRepository.findById(provinceId)
                .orElseThrow(() -> new RessourceNotFoundException("Province", provinceId));
        validationService.verifierPays(province.getPays());
        List<Commune> communes = communeRepository.findByProvinceId(provinceId).stream()
                .filter(c -> PAYS.equals(c.getPays()))
                .toList();
        return trierParNom(communes, Commune::getNom).stream()
                .map(commune -> new GeographieDtos.CommuneReponse(commune.getId(),
                        commune.getProvince().getId(), commune.getCode(), commune.getNom(), PAYS))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GeographieDtos.ZoneReponse> listerZones(Long communeId) {
        Commune commune = communeRepository.findById(communeId)
                .orElseThrow(() -> new RessourceNotFoundException("Commune", communeId));
        validationService.verifierPays(commune.getPays());
        List<Zone> zones = zoneRepository.findByCommuneId(communeId).stream()
                .filter(z -> PAYS.equals(z.getPays()))
                .toList();
        return trierParNom(zones, Zone::getNom).stream()
                .map(zone -> new GeographieDtos.ZoneReponse(zone.getId(), zone.getCommune().getId(),
                        zone.getCode(), zone.getNom(), PAYS))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GeographieDtos.CollineReponse> listerCollines(Long zoneId) {
        Zone zone = zoneRepository.findById(zoneId)
                .orElseThrow(() -> new RessourceNotFoundException("Zone", zoneId));
        validationService.verifierPays(zone.getPays());
        List<Colline> collines = collineRepository.findByZoneId(zoneId).stream()
                .filter(c -> PAYS.equals(c.getPays()))
                .toList();
        return trierParNom(collines, Colline::getNom).stream()
                .map(colline -> new GeographieDtos.CollineReponse(colline.getId(), colline.getZone().getId(),
                        colline.getCode(), colline.getNom(), PAYS))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GeographieDtos.RechercheReponse> rechercher(String q, GeographieDtos.NiveauRecherche niveau) {
        String normalise = normaliser(q);
        if (normalise.isEmpty()) {
            return List.of();
        }
        List<GeographieDtos.RechercheReponse> resultats = new ArrayList<>();
        if (niveau == null || niveau == GeographieDtos.NiveauRecherche.PROVINCE) {
            trierParNom(provinceRepository.findAll().stream().filter(p -> PAYS.equals(p.getPays())).toList(),
                    Province::getNom).stream()
                    .filter(p -> correspond(p.getNom(), p.getCode(), normalise))
                    .forEach(p -> resultats.add(new GeographieDtos.RechercheReponse(
                            GeographieDtos.NiveauRecherche.PROVINCE, p.getId(), p.getCode(), p.getNom(), PAYS,
                            p.getId(), null, null, null)));
        }
        if (niveau == null || niveau == GeographieDtos.NiveauRecherche.COMMUNE) {
            trierParNom(communeRepository.findAll().stream().filter(c -> PAYS.equals(c.getPays())).toList(),
                    Commune::getNom).stream()
                    .filter(c -> correspond(c.getNom(), c.getCode(), normalise))
                    .forEach(c -> resultats.add(new GeographieDtos.RechercheReponse(
                            GeographieDtos.NiveauRecherche.COMMUNE, c.getId(), c.getCode(), c.getNom(), PAYS,
                            c.getProvince().getId(), c.getId(), null, null)));
        }
        if (niveau == null || niveau == GeographieDtos.NiveauRecherche.ZONE) {
            trierParNom(zoneRepository.findAll().stream().filter(z -> PAYS.equals(z.getPays())).toList(),
                    Zone::getNom).stream()
                    .filter(z -> correspond(z.getNom(), z.getCode(), normalise))
                    .forEach(z -> resultats.add(new GeographieDtos.RechercheReponse(
                            GeographieDtos.NiveauRecherche.ZONE, z.getId(), z.getCode(), z.getNom(), PAYS,
                            z.getCommune().getProvince().getId(), z.getCommune().getId(), z.getId(), null)));
        }
        if (niveau == null || niveau == GeographieDtos.NiveauRecherche.COLLINE) {
            trierParNom(collineRepository.findAll().stream().filter(c -> PAYS.equals(c.getPays())).toList(),
                    Colline::getNom).stream()
                    .filter(c -> correspond(c.getNom(), c.getCode(), normalise))
                    .forEach(c -> resultats.add(new GeographieDtos.RechercheReponse(
                            GeographieDtos.NiveauRecherche.COLLINE, c.getId(), c.getCode(), c.getNom(), PAYS,
                            c.getZone().getCommune().getProvince().getId(), c.getZone().getCommune().getId(),
                            c.getZone().getId(), c.getId())));
        }
        return resultats.stream().limit(LIMITE_RECHERCHE).toList();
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
        validationService.verifierPaysFacultatif(requete.countryCode());
        Province province = new Province();
        province.setCode(requete.code());
        province.setNom(requete.nom());
        province.setPays(PAYS);
        province = provinceRepository.save(province);
        return new GeographieDtos.ProvinceReponse(province.getId(), province.getCode(), province.getNom(), PAYS);
    }

    @Transactional
    public GeographieDtos.CommuneReponse creerCommune(GeographieDtos.CommuneRequete requete) {
        validationService.verifierPaysFacultatif(requete.countryCode());
        GeographieValidationService.ChaineHierarchique chaine = validationService.resoudre(
                requete.provinceId(), null, null, null);
        Commune commune = new Commune();
        commune.setProvince(chaine.province());
        commune.setCode(requete.code());
        commune.setNom(requete.nom());
        commune.setPays(PAYS);
        commune = communeRepository.save(commune);
        return new GeographieDtos.CommuneReponse(commune.getId(), chaine.province().getId(), commune.getCode(),
                commune.getNom(), PAYS);
    }

    @Transactional
    public GeographieDtos.ZoneReponse creerZone(GeographieDtos.ZoneRequete requete) {
        validationService.verifierPaysFacultatif(requete.countryCode());
        Commune commune = communeRepository.findById(requete.communeId())
                .orElseThrow(() -> new RessourceNotFoundException("Commune", requete.communeId()));
        validationService.verifierPays(commune.getPays());
        validationService.verifierPays(commune.getProvince().getPays());
        Zone zone = new Zone();
        zone.setCommune(commune);
        zone.setCode(requete.code());
        zone.setNom(requete.nom());
        zone.setPays(PAYS);
        zone = zoneRepository.save(zone);
        return new GeographieDtos.ZoneReponse(zone.getId(), commune.getId(), zone.getCode(),
                zone.getNom(), PAYS);
    }

    @Transactional
    public GeographieDtos.CollineReponse creerColline(GeographieDtos.CollineRequete requete) {
        validationService.verifierPaysFacultatif(requete.countryCode());
        Zone zone = zoneRepository.findById(requete.zoneId())
                .orElseThrow(() -> new RessourceNotFoundException("Zone", requete.zoneId()));
        validationService.verifierPays(zone.getPays());
        validationService.verifierPays(zone.getCommune().getPays());
        Colline colline = new Colline();
        colline.setZone(zone);
        colline.setCode(requete.code());
        colline.setNom(requete.nom());
        colline.setPays(PAYS);
        colline = collineRepository.save(colline);
        return new GeographieDtos.CollineReponse(colline.getId(), zone.getId(), colline.getCode(),
                colline.getNom(), PAYS);
    }

    @Transactional
    public GeographieDtos.LocalisationReponse creerLocalisation(GeographieDtos.LocalisationRequete requete) {
        validationService.verifierPaysFacultatif(requete.countryCode());
        GeographieValidationService.ChaineHierarchique chaine = validationService.resoudre(
                requete.provinceId(), requete.communeId(), requete.zoneId(), requete.collineId());
        Localisation localisation = new Localisation();
        localisation.setProvince(chaine.province());
        localisation.setCommune(chaine.commune());
        localisation.setZone(chaine.zone());
        localisation.setColline(chaine.colline());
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
                localisation.getLongitude(),
                PAYS
        );
    }

    private <T> List<T> trierParNom(List<T> elements, Function<T, String> extracteurNom) {
        Collator collator = Collator.getInstance(Locale.FRENCH);
        return elements.stream()
                .sorted(Comparator.comparing(extracteurNom, collator::compare))
                .toList();
    }

    private boolean correspond(String nom, String code, String requeteNormalisee) {
        return normaliser(nom).contains(requeteNormalisee) || normaliser(code).contains(requeteNormalisee);
    }

    private String normaliser(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return "";
        }
        return Normalizer.normalize(valeur, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }
}
