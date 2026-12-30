package bi.bss.backend.institution.service;

import bi.bss.backend.audit.service.AuditService;
import bi.bss.backend.common.exception.ConflitException;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.enums.StatutInstitution;
import bi.bss.backend.institution.dto.CreateInstitutionRequest;
import bi.bss.backend.institution.dto.InstitutionLegereResponse;
import bi.bss.backend.institution.dto.InstitutionReferentielResponse;
import bi.bss.backend.institution.dto.InstitutionResponse;
import bi.bss.backend.institution.dto.UpdateInstitutionRequest;
import bi.bss.backend.institution.entity.Institution;
import bi.bss.backend.institution.entity.InstitutionPublique;
import bi.bss.backend.institution.repository.InstitutionPubliqueRepository;
import bi.bss.backend.institution.repository.InstitutionRepository;
import bi.bss.backend.securite.security.SecuriteUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class InstitutionGestionService {

    private static final String STATUT_ACTIF = "ACTIVE";

    private static final List<InstitutionReferentielResponse> REFERENTIEL_BURUNDI = List.of(
            new InstitutionReferentielResponse("PRESIDENCE", "Presidence de la Republique", "INSTITUTION_ETAT", false, null),
            new InstitutionReferentielResponse("PREMIER_MINISTERE", "Premier Ministere", "INSTITUTION_ETAT", false, null),
            new InstitutionReferentielResponse("MIN_INTERIEUR", "Ministere de l Interieur", "MINISTERE", false, null),
            new InstitutionReferentielResponse("MIN_AFFAIRES_ETRANGERES", "Ministere des Affaires etrangeres", "MINISTERE", false, null),
            new InstitutionReferentielResponse("MIN_FINANCES", "Ministere des Finances", "MINISTERE", false, null),
            new InstitutionReferentielResponse("MIN_JUSTICE", "Ministere de la Justice", "MINISTERE", false, null),
            new InstitutionReferentielResponse("MIN_SANTE", "Ministere de la Sante", "MINISTERE", false, null),
            new InstitutionReferentielResponse("MIN_EDUCATION", "Ministere de l Education nationale", "MINISTERE", false, null),
            new InstitutionReferentielResponse("MIN_AGRICULTURE", "Ministere de l Agriculture", "MINISTERE", false, null),
            new InstitutionReferentielResponse("MIN_TRAVAUX_PUBLICS", "Ministere des Travaux publics", "MINISTERE", false, null),
            new InstitutionReferentielResponse("MIN_COMMERCE", "Ministere du Commerce", "MINISTERE", false, null),
            new InstitutionReferentielResponse("ASSEMBLEE_NATIONALE", "Assemblee nationale", "INSTITUTION_ETAT", false, null),
            new InstitutionReferentielResponse("SENAT", "Senat", "INSTITUTION_ETAT", false, null),
            new InstitutionReferentielResponse("BANQUE_CENTRALE", "Banque Centrale du Burundi", "ETABLISSEMENT_PUBLIC", false, null),
            new InstitutionReferentielResponse("DIRECTION_IMPOTS", "Direction Generale des Impots", "ETABLISSEMENT_PUBLIC", false, null),
            new InstitutionReferentielResponse("ETAT_CIVIL_BUJUMBURA", "Direction de l Etat civil de Bujumbura", "DIRECTION", false, null),
            new InstitutionReferentielResponse("MAIRIE_BUJUMBURA", "Mairie de Bujumbura", "COLLECTIVITE_LOCALE", false, null)
    );

    private final InstitutionRepository institutionRepository;
    private final InstitutionPubliqueRepository institutionPubliqueRepository;
    private final AuditService auditService;

    public InstitutionGestionService(InstitutionRepository institutionRepository,
                                     InstitutionPubliqueRepository institutionPubliqueRepository,
                                     AuditService auditService) {
        this.institutionRepository = institutionRepository;
        this.institutionPubliqueRepository = institutionPubliqueRepository;
        this.auditService = auditService;
    }

    @Transactional
    public InstitutionResponse creer(CreateInstitutionRequest requete) {
        String code = normaliserCode(requete.code());
        if (institutionRepository.existsByCode(code)) {
            throw new ConflitException("Une institution existe deja avec le code " + code);
        }
        Institution institution = new Institution();
        institution.setCode(code);
        institution.setName(nettoyer(requete.name()));
        institution.setType(nettoyer(requete.type()));
        institution.setStatus(normaliserStatut(requete.status()));
        institution.setContactEmail(nettoyer(requete.contactEmail()));
        institution.setContactPhone(nettoyer(requete.contactPhone()));
        institution.setAddress(nettoyer(requete.address()));
        institution = institutionRepository.save(institution);

        InstitutionPublique publique = synchroniser(institution);
        auditService.auditer(SecuriteUtils.utilisateurId(), "CREATION_INSTITUTION_GESTION",
                "institution", publique.getId());
        return mapper(institution, publique.getId());
    }

    @Transactional(readOnly = true)
    public Page<InstitutionResponse> lister(String status, String search, Pageable pageable) {
        Specification<Institution> specification = (root, requete, cb) -> cb.conjunction();
        if (status != null && !status.isBlank()) {
            String statutNormalise = status.trim().toUpperCase(Locale.ROOT);
            specification = specification.and((root, requete, cb) ->
                    cb.equal(root.get("status"), statutNormalise));
        }
        if (search != null && !search.isBlank()) {
            String motif = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
            specification = specification.and((root, requete, cb) -> cb.or(
                    cb.like(cb.lower(root.get("code")), motif),
                    cb.like(cb.lower(root.get("name")), motif)));
        }
        return institutionRepository.findAll(specification, pageable)
                .map(institution -> mapper(institution, publiqueId(institution.getId())));
    }

    @Transactional(readOnly = true)
    public List<InstitutionLegereResponse> listerLegeresActives() {
        return institutionRepository.findByStatusOrderByNameAsc(STATUT_ACTIF).stream()
                .map(institution -> new InstitutionLegereResponse(
                        institution.getId(),
                        institution.getCode(),
                        institution.getName(),
                        institution.getStatus(),
                        publiqueId(institution.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InstitutionReferentielResponse> listerReferentielBurundi() {
        Map<String, Institution> parCode = institutionRepository.findAll().stream()
                .collect(Collectors.toMap(Institution::getCode, Function.identity(), (premier, second) -> premier));
        return REFERENTIEL_BURUNDI.stream()
                .map(reference -> {
                    Institution institution = parCode.get(reference.code());
                    boolean disponible = institution != null && STATUT_ACTIF.equals(institution.getStatus());
                    return new InstitutionReferentielResponse(
                            reference.code(),
                            reference.name(),
                            reference.type(),
                            disponible,
                            disponible ? institution.getId() : null
                    );
                })
                .toList();
    }

    @Transactional
    public InstitutionResponse modifier(UUID id, UpdateInstitutionRequest requete) {
        Institution institution = institutionRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Institution", id));
        if (requete.code() != null && !requete.code().isBlank()) {
            String code = normaliserCode(requete.code());
            if (!code.equals(institution.getCode()) && institutionRepository.existsByCode(code)) {
                throw new ConflitException("Une institution existe deja avec le code " + code);
            }
            institution.setCode(code);
        }
        if (requete.name() != null && !requete.name().isBlank()) {
            institution.setName(nettoyer(requete.name()));
        }
        if (requete.type() != null && !requete.type().isBlank()) {
            institution.setType(nettoyer(requete.type()));
        }
        if (requete.status() != null && !requete.status().isBlank()) {
            institution.setStatus(normaliserStatut(requete.status()));
        }
        if (requete.contactEmail() != null) {
            institution.setContactEmail(nettoyer(requete.contactEmail()));
        }
        if (requete.contactPhone() != null) {
            institution.setContactPhone(nettoyer(requete.contactPhone()));
        }
        if (requete.address() != null) {
            institution.setAddress(nettoyer(requete.address()));
        }
        institution = institutionRepository.save(institution);
        InstitutionPublique publique = synchroniser(institution);
        auditService.auditer(SecuriteUtils.utilisateurId(), "MODIFICATION_INSTITUTION_GESTION",
                "institution", publique.getId());
        return mapper(institution, publique.getId());
    }

    private InstitutionPublique synchroniser(Institution institution) {
        InstitutionPublique publique = institutionPubliqueRepository
                .findByInstitutionId(institution.getId())
                .orElseGet(InstitutionPublique::new);
        publique.setInstitutionId(institution.getId());
        publique.setNomOfficiel(institution.getName());
        publique.setTypeInstitution(institution.getType());
        publique.setStatut(versStatutInstitution(institution.getStatus()));
        publique.setAdresseEmail(institution.getContactEmail());
        publique.setTelephone(tronquer(institution.getContactPhone(), 30));
        publique.setAdresse(tronquer(institution.getAddress(), 255));
        publique.setEstSupprime(false);
        return institutionPubliqueRepository.save(publique);
    }

    private Long publiqueId(UUID institutionId) {
        return institutionPubliqueRepository.findByInstitutionId(institutionId)
                .map(InstitutionPublique::getId)
                .orElse(null);
    }

    private InstitutionResponse mapper(Institution institution, Long institutionPubliqueId) {
        return new InstitutionResponse(
                institution.getId(),
                institution.getCode(),
                institution.getName(),
                institution.getType(),
                institution.getStatus(),
                institution.getContactEmail(),
                institution.getContactPhone(),
                institution.getAddress(),
                institutionPubliqueId,
                institution.getCreatedAt(),
                institution.getUpdatedAt()
        );
    }

    private String normaliserCode(String code) {
        return nettoyer(code).toUpperCase(Locale.ROOT);
    }

    private String normaliserStatut(String status) {
        if (status == null || status.isBlank()) {
            return STATUT_ACTIF;
        }
        return status.trim().toUpperCase(Locale.ROOT);
    }

    private StatutInstitution versStatutInstitution(String status) {
        return switch (status) {
            case "INACTIVE" -> StatutInstitution.INACTIF;
            case "SUSPENDED" -> StatutInstitution.SUSPENDU;
            default -> StatutInstitution.ACTIF;
        };
    }

    private String nettoyer(String valeur) {
        if (valeur == null) {
            return null;
        }
        String nettoye = valeur.trim();
        return nettoye.isEmpty() ? null : nettoye;
    }

    private String tronquer(String valeur, int longueurMax) {
        return valeur == null || valeur.length() <= longueurMax
                ? valeur : valeur.substring(0, longueurMax);
    }
}
