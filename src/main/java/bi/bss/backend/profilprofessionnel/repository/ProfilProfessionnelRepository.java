package bi.bss.backend.profilprofessionnel.repository;

import bi.bss.backend.profilprofessionnel.entity.ProfilProfessionnel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProfilProfessionnelRepository extends JpaRepository<ProfilProfessionnel, Long> {
    Optional<ProfilProfessionnel> findByUtilisateurId(Long utilisateurId);
}
