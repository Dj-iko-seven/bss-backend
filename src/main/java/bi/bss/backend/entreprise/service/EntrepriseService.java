package bi.bss.backend.entreprise.service;

import bi.bss.backend.entreprise.dto.request.AjouterActiviteEntrepriseRequest;
import bi.bss.backend.entreprise.dto.request.AjouterSpecialiteEntrepriseRequest;
import bi.bss.backend.entreprise.dto.request.AjouterZoneInterventionRequest;
import bi.bss.backend.entreprise.dto.request.CreerOuMettreAJourEntrepriseRequest;
import bi.bss.backend.entreprise.dto.response.ActiviteEntrepriseResponse;
import bi.bss.backend.entreprise.dto.response.EntrepriseResponse;
import bi.bss.backend.entreprise.dto.response.SpecialiteEntrepriseResponse;
import bi.bss.backend.entreprise.dto.response.ZoneInterventionResponse;

import java.util.List;

public interface EntrepriseService {
    EntrepriseResponse monProfil(Long utilisateurId);

    EntrepriseResponse creerOuMettreAJour(Long utilisateurId, CreerOuMettreAJourEntrepriseRequest req);

    List<ActiviteEntrepriseResponse> listerActivites(Long utilisateurId);

    ActiviteEntrepriseResponse ajouterActivite(Long utilisateurId, AjouterActiviteEntrepriseRequest req);

    void supprimerActivite(Long utilisateurId, Long activiteId);

    List<SpecialiteEntrepriseResponse> listerSpecialites(Long utilisateurId);

    SpecialiteEntrepriseResponse ajouterSpecialite(Long utilisateurId, AjouterSpecialiteEntrepriseRequest req);

    void supprimerSpecialite(Long utilisateurId, Long specialiteId);

    List<ZoneInterventionResponse> listerZonesIntervention(Long utilisateurId);

    ZoneInterventionResponse ajouterZoneIntervention(Long utilisateurId, AjouterZoneInterventionRequest req);

    ZoneInterventionResponse mettreAJourZoneIntervention(Long utilisateurId, Long zoneId, AjouterZoneInterventionRequest req);

    void supprimerZoneIntervention(Long utilisateurId, Long zoneId);

    java.util.List<bi.bss.backend.entreprise.dto.response.DocumentEntrepriseResponse> listerJustificatifs(Long utilisateurId);

    bi.bss.backend.entreprise.dto.response.DocumentEntrepriseResponse ajouterJustificatif(Long utilisateurId, Long documentId, String typeJustificatif);

    void supprimerJustificatif(Long utilisateurId, Long id);
}


