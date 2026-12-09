-- Add internal reference for webhook idempotency/matching
ALTER TABLE transactions_paiement
    ADD COLUMN IF NOT EXISTS reference_interne VARCHAR(100);

CREATE UNIQUE INDEX IF NOT EXISTS uq_transactions_paiement_reference_interne
    ON transactions_paiement(reference_interne)
    WHERE reference_interne IS NOT NULL;
