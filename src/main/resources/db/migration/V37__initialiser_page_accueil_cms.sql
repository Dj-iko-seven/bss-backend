DO $$
DECLARE
    accueil_id BIGINT;
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pages_cms WHERE LOWER(code) = 'accueil'
    ) THEN
        IF EXISTS (
            SELECT 1 FROM pages_cms WHERE LOWER(code) = 'page_accueil'
        ) THEN
            UPDATE pages_cms
            SET code = 'ACCUEIL',
                titre = CASE WHEN titre IS NULL OR BTRIM(titre) = '' THEN 'Page d''accueil BSS' ELSE titre END
            WHERE LOWER(code) = 'page_accueil';
        ELSE
            INSERT INTO pages_cms (code, titre, statut)
            VALUES ('ACCUEIL', 'Page d''accueil BSS', 'BROUILLON');
        END IF;
    END IF;

    SELECT id INTO accueil_id
    FROM pages_cms
    WHERE LOWER(code) = 'accueil'
    LIMIT 1;

    INSERT INTO sections_cms (page_id, code, titre, contenu, ordre_affichage, est_visible)
    SELECT accueil_id, v.code, v.titre, v.contenu, v.ordre_affichage, TRUE
    FROM (VALUES
        ('hero', 'Bienvenue sur Burundi Smart Service',
         'Accédez aux services publics, démarches, entreprises et opportunités depuis une seule plateforme.', 1),
        ('presentation_bss', 'À propos de BSS',
         'Présentez ici les objectifs, avantages et fonctionnalités principales de la plateforme.', 2),
        ('services_publics', 'Services publics',
         'Découvrez les procédures administratives, les conditions d''accès et les informations officielles.', 3),
        ('espace_entreprises', 'Espace entreprises',
         'Découvrez le marché numérique, les opportunités et les services destinés aux entreprises.', 4),
        ('statistiques', 'Statistiques',
         'Les statistiques officielles seront publiées ici uniquement à partir de données vérifiées.', 5),
        ('pied_page', 'Informations utiles',
         'Coordonnées, liens utiles, mentions légales et réseaux sociaux.', 6)
    ) AS v(code, titre, contenu, ordre_affichage)
    WHERE NOT EXISTS (
        SELECT 1
        FROM sections_cms s
        WHERE s.page_id = accueil_id
          AND LOWER(s.code) = LOWER(v.code)
    );

    INSERT INTO versions_cms (page_id, numero, contenu_snapshot, statut, est_restauree, cree_par)
    SELECT accueil_id,
           1,
           jsonb_build_object(
               'page', jsonb_build_object(
                   'id', p.id,
                   'code', p.code,
                   'titre', p.titre,
                   'statut', p.statut,
                   'datePublication', p.date_publication,
                   'dateCreation', p.date_creation,
                   'dateModification', p.date_modification
               ),
               'sections', '[]'::jsonb
           ),
           p.statut,
           FALSE,
           p.cree_par
    FROM pages_cms p
    WHERE p.id = accueil_id
      AND NOT EXISTS (
          SELECT 1 FROM versions_cms v WHERE v.page_id = accueil_id
      );
END $$;
