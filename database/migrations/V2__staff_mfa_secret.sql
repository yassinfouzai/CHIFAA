-- Apply once to an existing CHIFAA database before deploying this backend.
ALTER TABLE staff
    ADD COLUMN IF NOT EXISTS mfa_secret_enc BYTEA;
