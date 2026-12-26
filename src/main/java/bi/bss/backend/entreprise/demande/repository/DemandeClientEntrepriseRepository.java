package bi.bss.backend.entreprise.demande.repository;

import bi.bss.backend.entreprise.demande.entity.DemandeClientEntreprise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DemandeClientEntrepriseRepository extends JpaRepository<DemandeClientEntreprise, Long> {
    List<DemandeClientEntreprise> findByProfilEntrepriseIdOrderByDateCreationDesc(Long profilEntrepriseId);
    List<DemandeClientEntreprise> findByClientIdOrderByDateCreationDesc(Long clientId);
    long countByProfilEntrepriseId(Long profilEntrepriseId);
    long countByProfilEntrepriseIdAndStatut(Long profilEntrepriseId, DemandeClientEntreprise.Statut statut);
}
