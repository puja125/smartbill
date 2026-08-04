ALTER TABLE merchant
    ADD COLUMN keycloak_user_id VARCHAR(100);

ALTER TABLE merchant
    ADD CONSTRAINT uk_merchant_keycloak_user_id
        UNIQUE (keycloak_user_id);