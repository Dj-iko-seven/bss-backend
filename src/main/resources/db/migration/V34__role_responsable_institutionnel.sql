ALTER TABLE roles DROP CONSTRAINT IF EXISTS roles_code_check;
ALTER TABLE roles ADD CONSTRAINT roles_code_check
    CHECK (code IN ('SUPER_ADMINISTRATEUR', 'PUBLIC_AGENT', 'RESPONSABLE_INSTITUTIONNEL', 'ENTREPRISE', 'CITOYEN'));
INSERT INTO roles (code, libelle, description)
VALUES ('RESPONSABLE_INSTITUTIONNEL', 'Responsable institutionnel', 'Validation des connaissances de son institution')
ON CONFLICT (code) DO NOTHING;
