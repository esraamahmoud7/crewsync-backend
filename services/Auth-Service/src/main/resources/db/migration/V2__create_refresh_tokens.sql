CREATE TABLE refresh_tokens (
                                id CHAR(36) PRIMARY KEY,
                                token_hash VARCHAR(64) NOT NULL UNIQUE,
                                user_id CHAR(36) NOT NULL,
                                expiry_date TIMESTAMP(6) NOT NULL,
                                revoked BOOLEAN NOT NULL DEFAULT FALSE,

                                CONSTRAINT fk_refresh_token_user
                                    FOREIGN KEY (user_id)
                                        REFERENCES users(id)
                                        ON DELETE CASCADE
);

CREATE INDEX idx_refresh_token_user
    ON refresh_tokens(user_id);