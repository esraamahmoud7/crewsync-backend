
CREATE TABLE users (
                       id CHAR(36) PRIMARY KEY,
                       full_name VARCHAR(100) NOT NULL,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NULL,
                       avatar_url VARCHAR(500) NULL,
                       is_active BOOLEAN NOT NULL DEFAULT TRUE,
                       is_email_verified BOOLEAN NOT NULL DEFAULT FALSE,
                       created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                       updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
                           ON UPDATE CURRENT_TIMESTAMP(6)
);

CREATE TABLE oauth_accounts (
                                id CHAR(36) PRIMARY KEY,
                                user_id CHAR(36) NOT NULL,
                                provider VARCHAR(30) NOT NULL,
                                provider_user_id VARCHAR(255) NOT NULL,
                                provider_email VARCHAR(255) NULL,
                                created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                                updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
                                    ON UPDATE CURRENT_TIMESTAMP(6),

                                CONSTRAINT fk_oauth_user
                                    FOREIGN KEY (user_id) REFERENCES users(id),

                                CONSTRAINT uk_oauth_provider_user
                                    UNIQUE (provider, provider_user_id),

                                CONSTRAINT uk_oauth_user_provider
                                    UNIQUE (user_id, provider)
);

CREATE TABLE refresh_tokens (
                                id CHAR(36) PRIMARY KEY,
                                user_id CHAR(36) NOT NULL,
                                token_hash VARCHAR(255) NOT NULL UNIQUE,
                                device_name VARCHAR(150) NULL,
                                expires_at TIMESTAMP(6) NOT NULL,
                                revoked_at TIMESTAMP(6) NULL,
                                created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

                                CONSTRAINT fk_refresh_user
                                    FOREIGN KEY (user_id) REFERENCES users(id),

                                INDEX idx_refresh_user (user_id)
);

CREATE TABLE password_reset_tokens (
                                       id CHAR(36) PRIMARY KEY,
                                       user_id CHAR(36) NOT NULL,
                                       token_hash VARCHAR(255) NOT NULL UNIQUE,
                                       expires_at TIMESTAMP(6) NOT NULL,
                                       used_at TIMESTAMP(6) NULL,
                                       created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

                                       CONSTRAINT fk_password_reset_user
                                           FOREIGN KEY (user_id) REFERENCES users(id),

                                       INDEX idx_password_reset_user (user_id)
);

CREATE TABLE email_verification_tokens (
                                           id CHAR(36) PRIMARY KEY,
                                           user_id CHAR(36) NOT NULL,
                                           token_hash VARCHAR(255) NOT NULL UNIQUE,
                                           expires_at TIMESTAMP(6) NOT NULL,
                                           verified_at TIMESTAMP(6) NULL,
                                           created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

                                           CONSTRAINT fk_email_verification_user
                                               FOREIGN KEY (user_id) REFERENCES users(id),

                                           INDEX idx_email_verification_user (user_id)
);
