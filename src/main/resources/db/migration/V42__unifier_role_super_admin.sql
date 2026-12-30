-- V42 : unification du role super administrateur vers SUPER_ADMIN

DO $$
DECLARE
    ancien_id BIGINT;
    canonique_id BIGINT;
BEGIN
    SELECT id INTO ancien_id FROM roles WHERE code = 'SUPER_ADMINISTRATEUR';
    SELECT id INTO canonique_id FROM roles WHERE code = 'SUPER_ADMIN';

    IF ancien_id IS NOT NULL AND canonique_id IS NULL THEN
        UPDATE roles
        SET code = 'SUPER_ADMIN',
            libelle = 'Super administrateur',
            description = 'Controle general de la plateforme',
            date_modification = CURRENT_TIMESTAMP
        WHERE id = ancien_id;
    ELSIF ancien_id IS NOT NULL AND canonique_id IS NOT NULL AND ancien_id <> canonique_id THEN
        IF EXISTS (SELECT 1 FROM journaux_activite WHERE role_id = canonique_id) THEN
            RAISE EXCEPTION 'Le role SUPER_ADMIN cree en V41 est deja reference par des journaux d audit';
        END IF;

        INSERT INTO roles_permissions (role_id, permission_id)
        SELECT ancien_id, rp.permission_id
        FROM roles_permissions rp
        WHERE rp.role_id = canonique_id
        ON CONFLICT DO NOTHING;

        INSERT INTO utilisateurs_roles (utilisateur_id, role_id)
        SELECT ur.utilisateur_id, ancien_id
        FROM utilisateurs_roles ur
        WHERE ur.role_id = canonique_id
        ON CONFLICT DO NOTHING;
        DELETE FROM utilisateurs_roles WHERE role_id = canonique_id;

        DELETE FROM regles_acces_documents ancienne
        USING regles_acces_documents existante
        WHERE ancienne.role_id = canonique_id
          AND existante.role_id = ancien_id
          AND ancienne.type_document_id IS NOT DISTINCT FROM existante.type_document_id
          AND ancienne.institution_id IS NOT DISTINCT FROM existante.institution_id
          AND ancienne.action = existante.action;
        UPDATE regles_acces_documents
        SET role_id = ancien_id
        WHERE role_id = canonique_id;

        DELETE FROM roles_permissions WHERE role_id = canonique_id;
        DELETE FROM roles WHERE id = canonique_id;

        UPDATE roles
        SET code = 'SUPER_ADMIN',
            libelle = 'Super administrateur',
            description = 'Controle general de la plateforme',
            date_modification = CURRENT_TIMESTAMP
        WHERE id = ancien_id;
    END IF;

    UPDATE roles
    SET libelle = 'Super administrateur',
        description = 'Controle general de la plateforme',
        date_modification = CURRENT_TIMESTAMP
    WHERE code = 'SUPER_ADMIN';
END $$;

UPDATE permissions
SET code = REPLACE(code, 'SUPER_ADMINISTRATEUR', 'SUPER_ADMIN')
WHERE code LIKE '%SUPER_ADMINISTRATEUR%';

ALTER TABLE roles DROP CONSTRAINT IF EXISTS roles_code_check;
ALTER TABLE roles ADD CONSTRAINT roles_code_check
    CHECK (code IN ('SUPER_ADMIN', 'PUBLIC_AGENT', 'ENTREPRISE', 'CITOYEN'));
