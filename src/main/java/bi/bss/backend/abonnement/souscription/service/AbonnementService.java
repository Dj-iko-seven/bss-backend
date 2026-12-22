package bi.bss.backend.abonnement.souscription.service;

import bi.bss.backend.abonnement.souscription.entity.Souscription;

import java.util.List;
import java.util.Optional;

public interface AbonnementService {
    Optional<Souscription> souscriptionActivePourVendeur(Long utilisateurId);

    boolean peutPublierProduit(Long utilisateurId, long nombreProduitsPubliesActuels);

    Souscription souscrire(Long utilisateurId, Long formuleId);

    Optional<Souscription> monAbonnement(Long utilisateurId);

    List<Souscription> historique(Long utilisateurId);
}
