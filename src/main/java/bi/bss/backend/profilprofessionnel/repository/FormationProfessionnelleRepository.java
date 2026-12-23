package bi.bss.backend.profilprofessionnel.repository;
import bi.bss.backend.profilprofessionnel.entity.FormationProfessionnelle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface FormationProfessionnelleRepository extends JpaRepository<FormationProfessionnelle,Long> {
    List<FormationProfessionnelle> findByProfilProfessionnelUtilisateurIdOrderByDateDebutDesc(Long utilisateurId);
    Optional<FormationProfessionnelle> findByIdAndProfilProfessionnelUtilisateurId(Long id, Long utilisateurId);
}
