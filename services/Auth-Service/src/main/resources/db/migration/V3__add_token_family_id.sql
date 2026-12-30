ALTER TABLE refresh_tokens
    ADD COLUMN token_family_id CHAR(36) NOT NULL;