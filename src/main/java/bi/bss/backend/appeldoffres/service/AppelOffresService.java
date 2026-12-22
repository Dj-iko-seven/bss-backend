package bi.bss.backend.appeldoffres.service;

import bi.bss.backend.appeldoffres.dto.AppelOffresResponse;
import bi.bss.backend.appeldoffres.dto.CreerAppelOffresRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AppelOffresService {
    Page<AppelOffresResponse> listerPublies(Pageable pageable);

    AppelOffresResponse obtenir(Long id);

    AppelOffresResponse creer(Long utilisateurId, CreerAppelOffresRequest req);

    AppelOffresResponse publier(Long utilisateurId, Long id);
}
