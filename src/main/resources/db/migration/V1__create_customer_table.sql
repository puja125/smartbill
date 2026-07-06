CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE customer
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    merchant_id UUID NOT NULL,

    customer_code VARCHAR(100) NOT NULL,

    first_name VARCHAR(100) NOT NULL,

    last_name VARCHAR(100),

    email VARCHAR(255),

    phone VARCHAR(20),

    status VARCHAR(20) NOT NULL,

    version BIGINT NOT NULL DEFAULT 0,

    created_at TIMESTAMP NOT NULL,

    created_by VARCHAR(100) NOT NULL,

    updated_at TIMESTAMP NOT NULL,

    updated_by VARCHAR(100) NOT NULL
);

CREATE UNIQUE INDEX uk_customer_code
    ON customer(merchant_id, customer_code);

CREATE UNIQUE INDEX uk_customer_email
    ON customer(merchant_id, email);

CREATE UNIQUE INDEX uk_customer_phone
    ON customer(merchant_id, phone);

CREATE INDEX idx_customer_status
    ON customer(status);

CREATE INDEX idx_customer_first_name
    ON customer(first_name);