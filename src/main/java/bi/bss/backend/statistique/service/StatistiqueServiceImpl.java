package bi.bss.backend.statistique.service;

import bi.bss.backend.administrateur.repository.ProfilAdministrateurPublicRepository;
import bi.bss.backend.appeldoffres.entity.AppelOffres;
import bi.bss.backend.appeldoffres.repository.AppelOffresRepository;
import bi.bss.backend.assistance.repository.DemandeAssistanceRepository;
import bi.bss.backend.enums.StatutServicePublic;
import bi.bss.backend.enums.StatutAssistance;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.opportunite.publication.entity.Opportunite;
import bi.bss.backend.opportunite.publication.repository.OpportuniteRepository;
import bi.bss.backend.profil.service.CitoyenService;
import bi.bss.backend.securite.security.SecuriteUtils;
import bi.bss.backend.service.repository.ServicePublicRepository;
import bi.bss.backend.statistique.dto.TableauDeBordResponse;
import bi.bss.backend.statistique.dto.TableauDeBordInstitutionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatistiqueServiceImpl implements StatistiqueService {

    private final bi.bss.backend.marche.produit.repository.ProduitRepository produitRepository;
    private final OpportuniteRepository opportuniteRepository;
    private final AppelOffresRepository appelOffresRepository;
    private final ServicePublicRepository servicePublicRepository;
    private final DemandeAssistanceRepository demandeAssistanceRepository;
    private final ProfilAdministrateurPublicRepository profilAdminPublicRepository;

    @Override
    public TableauDeBordResponse tableauDeBord() {
        Long institutionId = null;
        if (SecuriteUtils.aRole("PUBLIC_AGENT") && !SecuriteUtils.aRole("SUPER_ADMINISTRATEUR")) {
            institutionId = profilAdminPublicRepository.findByUtilisateurId(SecuriteUtils.utilisateurId())
                    .map(p -> p.getInstitution().getId()).orElse(null);
        }
        final Long institutionFiltreId = institutionId;
        long produits = produitRepository.count();
        long opp = opportuniteRepository.findByStatutAndEstSupprimeLogiqueFalse(Opportunite.StatutOpportunite.PUBLIEE.name(),
                org.springframework.data.domain.PageRequest.of(0, 1)).getTotalElements();
        long ao = appelOffresRepository.findByStatutAndEstSupprimeLogiqueFalse(AppelOffres.StatutAppelOffres.PUBLIE.name(),
                org.springframework.data.domain.PageRequest.of(0, 1)).getTotalElements();
        long services = servicePublicRepository.findByStatut(StatutServicePublic.PUBLIE).stream()
                .filter(s -> !Boolean.TRUE.equals(s.getEstSupprime()))
                .filter(s -> institutionFiltreId == null || s.getInstitution().getId().equals(institutionFiltreId))
                .count();
        long demandes = demandeAssistanceRepository.findAll().stream()
                .filter(d -> !Boolean.TRUE.equals(d.getEstSupprime()))
                .filter(d -> institutionFiltreId == null || (d.getInstitution() != null && institutionFiltreId.equals(d.getInstitution().getId())))
                .count();
        return new TableauDeBordResponse(produits, opp, ao, services, demandes, institutionId);
    }

    @Override
    public TableauDeBordInstitutionResponse tableauDeBordInstitution() {
        Long utilisateurId = SecuriteUtils.utilisateurId();
        Long institutionId = profilAdminPublicRepository.findByUtilisateurId(utilisateurId)
                .map(profil -> profil.getInstitution().getId())
                .orElseThrow(() -> new RessourceNotFoundException("Profil administrateur public"));

        long servicesPublies = servicePublicRepository.findByStatut(StatutServicePublic.PUBLIE).stream()
                .filter(service -> !Boolean.TRUE.equals(service.getEstSupprime()))
                .filter(service -> institutionId.equals(service.getInstitution().getId()))
                .count();
        var demandes = demandeAssistanceRepository.findByInstitutionId(institutionId).stream()
                .filter(demande -> !Boolean.TRUE.equals(demande.getEstSupprime()))
                .toList();
        long resolues = demandes.stream()
                .filter(demande -> demande.getStatut() == StatutAssistance.RESOLUE
                        || demande.getStatut() == StatutAssistance.FERMEE)
                .count();

        return new TableauDeBordInstitutionResponse(institutionId, servicesPublies, demandes.size(),
                demandes.size() - resolues, resolues);
    }
}
