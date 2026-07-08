CREATE TABLE merchant
(
    id UUID PRIMARY KEY,

    merchant_code VARCHAR(100) NOT NULL,
    name VARCHAR(150) NOT NULL,

    merchant_type VARCHAR(50) NOT NULL,

    contact_person VARCHAR(100),

    contact_email VARCHAR(255),

    contact_phone VARCHAR(20),

    status VARCHAR(20) NOT NULL,

    address_line1 VARCHAR(255),
    address_line2 VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    country VARCHAR(100),
    postal_code VARCHAR(20),

    created_at TIMESTAMP NOT NULL,
    created_by VARCHAR(100) NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    updated_by VARCHAR(100) NOT NULL,

    version BIGINT,

    CONSTRAINT uk_merchant_code UNIQUE (merchant_code),
    CONSTRAINT uk_contact_email UNIQUE (contact_email)
);