-- Migration for mini_erp
-- Adds multi-tenant support enhancements to existing tables

USE mini_erp;

-- Add entreprise_id column to customers if it doesn't exist
ALTER TABLE customers 
ADD COLUMN IF NOT EXISTS entreprise_id BIGINT NULL;

-- Ensure proper indices on tenant_id and email for customers
CREATE INDEX IF NOT EXISTS idx_customer_tenant_id ON customers(tenant_id);
CREATE INDEX IF NOT EXISTS idx_customer_email_tenant ON customers(email, tenant_id);

-- Ensure proper indices on products
CREATE INDEX IF NOT EXISTS idx_product_tenant_id ON products(tenant_id);

-- Ensure proper indices on orders
CREATE INDEX IF NOT EXISTS idx_order_tenant_id ON orders(tenant_id);
CREATE INDEX IF NOT EXISTS idx_order_customer_id ON orders(customer_id);

-- Ensure proper indices on order_items
CREATE INDEX IF NOT EXISTS idx_order_item_tenant_id ON order_items(tenant_id);
CREATE INDEX IF NOT EXISTS idx_order_item_order_id ON order_items(order_id);

-- Ensure proper indices on invoices
CREATE INDEX IF NOT EXISTS idx_invoice_tenant_id ON invoices(tenant_id);
CREATE INDEX IF NOT EXISTS idx_invoice_order_id ON invoices(order_id);

-- Create entreprise_configs table in erp_db
CREATE TABLE IF NOT EXISTS erp_db.entreprise_configs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id VARCHAR(36) NOT NULL UNIQUE,
    default_currency VARCHAR(10),
    default_payment_terms INT,
    default_tax_rate DECIMAL(5,2),
    smtp_server VARCHAR(255),
    smtp_port INT,
    smtp_username VARCHAR(255),
    smtp_password VARCHAR(255),
    user_roles_json LONGTEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_tenant_id (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

COMMIT;
