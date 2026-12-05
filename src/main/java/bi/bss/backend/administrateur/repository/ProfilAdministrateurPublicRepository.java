package bi.bss.backend.administrateur.repository;

import bi.bss.backend.administrateur.entity.ProfilAdministrateurPublic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProfilAdministrateurPublicRepository
        extends JpaRepository<ProfilAdministrateurPublic, Long> {

    Optional<ProfilAdministrateurPublic> findByUtilisateurId(Long utilisateurId);

    List<ProfilAdministrateurPublic> findByInstitutionId(Long institutionId);

    boolean existsByUtilisateurId(Long utilisateurId);
}
