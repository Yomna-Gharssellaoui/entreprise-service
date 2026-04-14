-- Migration for fournisseur_db
-- Adds multi-tenant support to fournisseurs table

USE fournisseur_db;

-- Check if column already exists before adding
ALTER TABLE fournisseurs 
ADD COLUMN IF NOT EXISTS tenant_id VARCHAR(36) NOT NULL DEFAULT 'default-tenant' AFTER adresse;

ALTER TABLE fournisseurs 
ADD COLUMN IF NOT EXISTS entreprise_id BIGINT NULL AFTER tenant_id;

-- Create indices for performance
CREATE INDEX IF NOT EXISTS idx_tenant_id ON fournisseurs(tenant_id);
CREATE INDEX IF NOT EXISTS idx_email_tenant ON fournisseurs(email, tenant_id);

-- Make email unique per tenant instead of globally
-- Note: This requires dropping and recreating the unique constraint if it exists
ALTER TABLE fournisseurs DROP INDEX IF EXISTS email;
ALTER TABLE fournisseurs ADD UNIQUE INDEX unique_email_per_tenant (email, tenant_id);

COMMIT;
