-- Migration for mini_erp_user
-- Adds multi-tenant support to users table

USE mini_erp_user;

-- Check if columns already exist before adding
ALTER TABLE users 
ADD COLUMN IF NOT EXISTS tenant_id VARCHAR(36) NOT NULL DEFAULT 'default-tenant' AFTER role;

ALTER TABLE users 
ADD COLUMN IF NOT EXISTS entreprise_id BIGINT NULL AFTER tenant_id;

-- Create indices for performance
CREATE INDEX IF NOT EXISTS idx_tenant_id ON users(tenant_id);
CREATE INDEX IF NOT EXISTS idx_email_tenant ON users(email, tenant_id);

-- Ensure email is unique per tenant
ALTER TABLE users DROP INDEX IF EXISTS email;
ALTER TABLE users ADD UNIQUE INDEX unique_email_per_tenant (email, tenant_id);

COMMIT;
