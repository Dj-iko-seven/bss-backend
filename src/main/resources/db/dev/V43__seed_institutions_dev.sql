-- Seed de developpement uniquement (non charge en production)
INSERT INTO institutions (id, code, name, type, status, contact_email, contact_phone, address, created_at, updated_at)
VALUES
    ('11111111-1111-4111-8111-111111111111', 'MIN_INTERIEUR', 'Ministere de l Interieur', 'MINISTERE', 'ACTIVE',
     'contact@interieur.bi', '+25779000001', 'Bujumbura', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('22222222-2222-4222-8222-222222222222', 'ETAT_CIVIL_BUJUMBURA', 'Direction de l Etat civil de Bujumbura', 'DIRECTION', 'ACTIVE',
     'etatcivil@bujumbura.bi', '+25779000002', 'Bujumbura Mairie', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (code) DO NOTHING;

INSERT INTO institutions_publiques
    (nom_officiel, type_institution, statut, adresse_email, telephone, adresse, institution_id, date_creation, date_modification)
SELECT i.name, i.type, 'ACTIF', i.contact_email, i.contact_phone, i.address, i.id, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM institutions i
WHERE i.code IN ('MIN_INTERIEUR', 'ETAT_CIVIL_BUJUMBURA')
  AND NOT EXISTS (SELECT 1 FROM institutions_publiques ip WHERE ip.institution_id = i.id);
