-- V38 : compléments API pour écrans PUBLIC_ADMIN / BUSINESS / CITIZEN

ALTER TABLE demandes_administrateurs_publics
    ADD COLUMN IF NOT EXISTS ministere_rattachement VARCHAR(150),
    ADD COLUMN IF NOT EXISTS categorie_institution VARCHAR(100),
    ADD COLUMN IF NOT EXISTS adresse_institution VARCHAR(255),
    ADD COLUMN IF NOT EXISTS province_id BIGINT REFERENCES provinces(id),
    ADD COLUMN IF NOT EXISTS commune_id BIGINT REFERENCES communes(id);

ALTER TABLE profils_entreprises
    ADD COLUMN IF NOT EXISTS secteur_activite VARCHAR(150),
    ADD COLUMN IF NOT EXISTS province_id BIGINT REFERENCES provinces(id),
    ADD COLUMN IF NOT EXISTS commune_id BIGINT REFERENCES communes(id),
    ADD COLUMN IF NOT EXISTS informations_complementaires TEXT;

ALTER TABLE appels_offres
    ADD COLUMN IF NOT EXISTS est_archive BOOLEAN NOT NULL DEFAULT FALSE;

CREATE TABLE IF NOT EXISTS documents_appels_offres (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    appel_offres_id BIGINT NOT NULL REFERENCES appels_offres(id) ON DELETE CASCADE,
    document_id BIGINT NOT NULL REFERENCES documents(id),
    libelle VARCHAR(255),
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (appel_offres_id, document_id)
);

CREATE TABLE IF NOT EXISTS documents_entreprises (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    profil_entreprise_id BIGINT NOT NULL REFERENCES profils_entreprises(id) ON DELETE CASCADE,
    document_id BIGINT NOT NULL REFERENCES documents(id),
    type_justificatif VARCHAR(100) NOT NULL,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (profil_entreprise_id, document_id)
);

CREATE TABLE IF NOT EXISTS rappels_opportunites (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    utilisateur_id BIGINT NOT NULL REFERENCES utilisateurs(id) ON DELETE CASCADE,
    opportunite_id BIGINT NOT NULL REFERENCES opportunites(id) ON DELETE CASCADE,
    rappel_le TIMESTAMP,
    note VARCHAR(255),
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (utilisateur_id, opportunite_id)
);

CREATE INDEX IF NOT EXISTS idx_documents_appels_offres_appel ON documents_appels_offres(appel_offres_id);
CREATE INDEX IF NOT EXISTS idx_documents_entreprises_profil ON documents_entreprises(profil_entreprise_id);
CREATE INDEX IF NOT EXISTS idx_rappels_opportunites_utilisateur ON rappels_opportunites(utilisateur_id);
