package bi.bss.backend.statistique.service;

import bi.bss.backend.appeldoffres.entity.AppelOffres;
import bi.bss.backend.appeldoffres.repository.AppelOffresRepository;
import bi.bss.backend.marche.produit.entity.Produit;
import bi.bss.backend.marche.produit.repository.ProduitRepository;
import bi.bss.backend.opportunite.publication.entity.Opportunite;
import bi.bss.backend.opportunite.publication.repository.OpportuniteRepository;
import bi.bss.backend.statistique.dto.TableauDeBordResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatistiqueServiceImpl implements StatistiqueService {

    private final ProduitRepository produitRepository;
    private final OpportuniteRepository opportuniteRepository;
    private final AppelOffresRepository appelOffresRepository;

    @Override
    public TableauDeBordResponse tableauDeBord() {
        long produits = produitRepository.count();
        long opp = opportuniteRepository.findByStatutAndEstSupprimeLogiqueFalse(Opportunite.StatutOpportunite.PUBLIEE.name(),
                org.springframework.data.domain.PageRequest.of(0, 1)).getTotalElements();
        long ao = appelOffresRepository.findByStatutAndEstSupprimeLogiqueFalse(AppelOffres.StatutAppelOffres.PUBLIE.name(),
                org.springframework.data.domain.PageRequest.of(0, 1)).getTotalElements();
        return new TableauDeBordResponse(produits, opp, ao);
    }
}
