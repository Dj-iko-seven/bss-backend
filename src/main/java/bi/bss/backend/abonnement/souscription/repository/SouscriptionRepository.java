package bi.bss.backend.abonnement.souscription.repository;

import bi.bss.backend.abonnement.souscription.entity.Souscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SouscriptionRepository extends JpaRepository<Souscription, Long> {
    List<Souscription> findByUtilisateurIdOrderByDateCreationDesc(Long utilisateurId);

    Optional<Souscription> findFirstByUtilisateurIdAndStatutOrderByDateFinDesc(Long utilisateurId, String statut);

    List<Souscription> findByStatutOrderByDateCreationDesc(String statut);
}
