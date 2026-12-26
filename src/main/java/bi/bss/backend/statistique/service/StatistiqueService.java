package bi.bss.backend.statistique.service;

import bi.bss.backend.statistique.dto.TableauDeBordResponse;
import bi.bss.backend.statistique.dto.TableauDeBordInstitutionResponse;

public interface StatistiqueService {
    TableauDeBordResponse tableauDeBord();

    TableauDeBordInstitutionResponse tableauDeBordInstitution();
}
