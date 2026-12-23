package bi.bss.backend.profilprofessionnel.repository;
import bi.bss.backend.profilprofessionnel.entity.ExperienceProfessionnelle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface ExperienceProfessionnelleRepository extends JpaRepository<ExperienceProfessionnelle,Long> {
    List<ExperienceProfessionnelle> findByProfilProfessionnelUtilisateurIdOrderByDateDebutDesc(Long utilisateurId);
    Optional<ExperienceProfessionnelle> findByIdAndProfilProfessionnelUtilisateurId(Long id, Long utilisateurId);
}
