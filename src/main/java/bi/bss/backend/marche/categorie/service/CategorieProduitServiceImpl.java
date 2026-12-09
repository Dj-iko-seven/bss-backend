package bi.bss.backend.marche.categorie.service;

import bi.bss.backend.marche.categorie.dto.request.CreerCategorieProduitRequest;
import bi.bss.backend.marche.categorie.dto.response.CategorieProduitResponse;
import bi.bss.backend.marche.categorie.entity.CategorieProduit;
import bi.bss.backend.marche.categorie.repository.CategorieProduitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CategorieProduitServiceImpl implements CategorieProduitService {

    private final CategorieProduitRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<CategorieProduitResponse> listerActives() {
        return repository.findByActifTrueOrderByLibelleAsc().stream().map(this::toResponse).toList();
    }

    @Override
    public CategorieProduitResponse creer(CreerCategorieProduitRequest req) {
        if (repository.findByCode(req.code()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Code categorie deja utilise");
        }
        CategorieProduit c = new CategorieProduit();
        c.setCode(req.code());
        c.setLibelle(req.libelle());
        c.setDescription(req.description());
        if (req.parentId() != null) {
            CategorieProduit parent = repository.findById(req.parentId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parent introuvable"));
            c.setParent(parent);
        }
        c.setActif(true);
        return toResponse(repository.save(c));
    }

    private CategorieProduitResponse toResponse(CategorieProduit c) {
        return new CategorieProduitResponse(
                c.getId(),
                c.getCode(),
                c.getLibelle(),
                c.getDescription(),
                c.getParent() != null ? c.getParent().getId() : null,
                c.getActif()
        );
    }
}
