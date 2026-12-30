-- V41 : gestion des institutions par le super administrateur

ALTER TABLE roles DROP CONSTRAINT IF EXISTS roles_code_check;
ALTER TABLE roles ADD CONSTRAINT roles_code_check
    CHECK (code IN ('SUPER_ADMIN', 'SUPER_ADMINISTRATEUR', 'PUBLIC_AGENT', 'ENTREPRISE', 'CITOYEN'));

INSERT INTO roles (code, libelle, description)
SELECT 'SUPER_ADMIN', 'Super administrateur', 'Gestion des institutions et des rattachements'
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE code = 'SUPER_ADMIN');

INSERT INTO roles_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.code = 'SUPER_ADMIN'
  AND NOT EXISTS (SELECT 1 FROM roles_permissions rp WHERE rp.role_id = r.id AND rp.permission_id = p.id);

CREATE TABLE IF NOT EXISTS institutions (
    id UUID PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    type VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED')),
    contact_email VARCHAR(150),
    contact_phone VARCHAR(40),
    address TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_institutions_status ON institutions(status);

ALTER TABLE institutions_publiques
    ADD COLUMN IF NOT EXISTS institution_id UUID REFERENCES institutions(id);

CREATE INDEX IF NOT EXISTS idx_institutions_publiques_institution ON institutions_publiques(institution_id);
