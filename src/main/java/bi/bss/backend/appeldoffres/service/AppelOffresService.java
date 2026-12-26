package bi.bss.backend.appeldoffres.service;

import bi.bss.backend.appeldoffres.dto.AppelOffresResponse;
import bi.bss.backend.appeldoffres.dto.CreerAppelOffresRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Map;

public interface AppelOffresService {
    Page<AppelOffresResponse> listerPublies(Pageable pageable);
    AppelOffresResponse obtenir(Long id);
    AppelOffresResponse creer(Long utilisateurId, CreerAppelOffresRequest req);
    AppelOffresResponse publier(Long utilisateurId, Long id);
    AppelOffresResponse modifier(Long utilisateurId, Long id, CreerAppelOffresRequest req);
    void archiver(Long utilisateurId, Long id);
    void supprimer(Long utilisateurId, Long id);
    List<Map<String, Object>> listerDocuments(Long id);
    Map<String, Object> ajouterDocument(Long utilisateurId, Long id, Long documentId, String libelle);
}
