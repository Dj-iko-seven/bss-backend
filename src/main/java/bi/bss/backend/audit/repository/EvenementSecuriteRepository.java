package bi.bss.backend.audit.repository;

import bi.bss.backend.audit.entity.EvenementSecurite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvenementSecuriteRepository extends JpaRepository<EvenementSecurite, Long> {

    @EntityGraph(attributePaths = {"utilisateur"})
    Page<EvenementSecurite> findAllByOrderByDateEvenementDesc(Pageable pageable);
}
