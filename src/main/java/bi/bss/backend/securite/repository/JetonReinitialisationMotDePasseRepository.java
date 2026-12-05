package bi.bss.backend.securite.repository;

import bi.bss.backend.securite.entity.JetonReinitialisationMotDePasse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JetonReinitialisationMotDePasseRepository
        extends JpaRepository<JetonReinitialisationMotDePasse, Long> {

    Optional<JetonReinitialisationMotDePasse> findByJetonHash(String jetonHash);
}
