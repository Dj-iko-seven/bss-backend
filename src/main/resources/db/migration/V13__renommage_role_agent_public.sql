-- Renomme le role ADMIN_PUBLIC en PUBLIC_AGENT (libelle metier : Agent public).
ALTER TABLE roles DROP CONSTRAINT IF EXISTS roles_code_check;

UPDATE roles
SET code = 'PUBLIC_AGENT',
    libelle = 'Agent public',
    description = 'Gestion limitee a une institution publique'
WHERE code = 'ADMIN_PUBLIC';

ALTER TABLE roles
    ADD CONSTRAINT roles_code_check
    CHECK (code IN ('SUPER_ADMINISTRATEUR', 'PUBLIC_AGENT', 'ENTREPRISE', 'CITOYEN'));

-- Aligne les permissions du role agent public.
UPDATE permissions
SET code = 'PUBLIC_AGENT_DEMANDE_SOUMETTRE',
    libelle = 'Soumettre une demande agent public',
    module = 'PUBLIC_AGENT'
WHERE code = 'ADMIN_PUBLIC_DEMANDE_SOUMETTRE';

UPDATE permissions
SET code = 'PUBLIC_AGENT_DEMANDE_EXAMINER',
    libelle = 'Examiner les demandes agent public',
    module = 'PUBLIC_AGENT'
WHERE code = 'ADMIN_PUBLIC_DEMANDE_EXAMINER';

UPDATE permissions
SET code = 'PUBLIC_AGENT_VALIDER',
    libelle = 'Valider les demandes agent public',
    module = 'PUBLIC_AGENT'
WHERE code = 'ADMIN_PUBLIC_VALIDER';

-- Met a jour le type de document associe (code + libelle).
UPDATE types_documents
SET code = 'DOCUMENT_PUBLIC_AGENT',
    libelle = 'Document agent public',
    description = 'Justificatif de la demande PUBLIC_AGENT'
WHERE code = 'DOCUMENT_ADMIN_PUBLIC';
