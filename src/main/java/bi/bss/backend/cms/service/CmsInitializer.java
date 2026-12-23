package bi.bss.backend.cms.service;

import bi.bss.backend.cms.entity.PageCms;
import bi.bss.backend.cms.entity.SectionCms;
import bi.bss.backend.cms.repository.PageCmsRepository;
import bi.bss.backend.cms.repository.SectionCmsRepository;
import bi.bss.backend.enums.StatutCms;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class CmsInitializer implements ApplicationRunner {

    public static final String ACCUEIL_CODE = "ACCUEIL";

    private final PageCmsRepository pageRepository;
    private final SectionCmsRepository sectionRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        PageCms accueil = pageRepository.findByCodeIgnoreCase(ACCUEIL_CODE).orElseGet(() -> {
            PageCms legacy = pageRepository.findByCodeIgnoreCase("PAGE_ACCUEIL").orElse(null);
            if (legacy != null) {
                legacy.setCode(ACCUEIL_CODE);
                return pageRepository.save(legacy);
            }

            PageCms page = new PageCms();
            page.setCode(ACCUEIL_CODE);
            page.setTitre("Page d'accueil BSS");
            page.setStatut(StatutCms.BROUILLON);
            return pageRepository.save(page);
        });

        ajouterSectionSiAbsente(accueil, "hero", "Bienvenue sur Burundi Smart Service", 
                "Accédez aux services publics, démarches, entreprises et opportunités depuis une seule plateforme.",
                1);
        ajouterSectionSiAbsente(accueil, "presentation_bss", "À propos de BSS",
                "Présentez ici les objectifs, avantages et fonctionnalités principales de la plateforme.",
                2);
        ajouterSectionSiAbsente(accueil, "services_publics", "Services publics",
                "Découvrez les procédures administratives, les conditions d'accès et les informations officielles.",
                3);
        ajouterSectionSiAbsente(accueil, "espace_entreprises", "Espace entreprises",
                "Découvrez le marché numérique, les opportunités et les services destinés aux entreprises.",
                4);
        ajouterSectionSiAbsente(accueil, "statistiques", "Statistiques",
                "Les statistiques officielles seront publiées ici uniquement à partir de données vérifiées.",
                5);
        ajouterSectionSiAbsente(accueil, "pied_page", "Informations utiles",
                "Coordonnées, liens utiles, mentions légales et réseaux sociaux.",
                6);
    }

    private void ajouterSectionSiAbsente(PageCms page, String code, String titre, String contenu, int ordre) {
        if (sectionRepository.existsByPageIdAndCodeIgnoreCase(page.getId(), code)) {
            return;
        }
        SectionCms section = new SectionCms();
        section.setPage(page);
        section.setCode(code);
        section.setTitre(titre);
        section.setContenu(contenu);
        section.setOrdreAffichage(ordre);
        section.setEstVisible(true);
        sectionRepository.save(section);
    }
}
