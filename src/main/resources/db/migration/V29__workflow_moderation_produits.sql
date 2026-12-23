ALTER TABLE produits ADD COLUMN disponible BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE produits DROP CONSTRAINT IF EXISTS produits_statut_check;
ALTER TABLE produits ADD CONSTRAINT produits_statut_check CHECK (statut IN (
    'BROUILLON', 'EN_ATTENTE_VALIDATION', 'PUBLIE', 'REFUSE', 'SUSPENDU', 'ARCHIVE', 'MASQUE', 'SUPPRIME'
));
CREATE INDEX idx_produits_moderation ON produits(statut, date_creation);
ALTER TABLE decisions_moderation_produits DROP CONSTRAINT IF EXISTS decisions_moderation_produits_decision_check;
ALTER TABLE decisions_moderation_produits ADD CONSTRAINT decisions_moderation_produits_decision_check
    CHECK (decision IN ('APPROUVER', 'REFUSER', 'SUSPENDRE', 'REJETER_SIGNALEMENT', 'MASQUER', 'SUPPRIMER_LOGIQUEMENT'));
