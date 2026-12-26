package bi.bss.backend.opportunite.rappel.service;

import bi.bss.backend.opportunite.rappel.dto.RappelOpportuniteDtos;

import java.util.List;

public interface RappelOpportuniteService {
    List<RappelOpportuniteDtos.RappelReponse> mesRappels(Long utilisateurId);

    RappelOpportuniteDtos.RappelReponse creerOuMettreAJour(Long utilisateurId, RappelOpportuniteDtos.RappelRequete requete);

    void supprimer(Long utilisateurId, Long opportuniteId);
}
