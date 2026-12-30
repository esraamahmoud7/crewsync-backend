CREATE TABLE email_verification_tokens (
                                           id CHAR(36) PRIMARY KEY,
                                           token_hash VARCHAR(64) NOT NULL UNIQUE,
                                           user_id CHAR(36) NOT NULL,
                                           expiry_date TIMESTAMP(6) NOT NULL,
                                           used BOOLEAN NOT NULL DEFAULT FALSE,

                                           CONSTRAINT fk_email_verification_user
                                               FOREIGN KEY (user_id)
                                                   REFERENCES users(id)
                                                   ON DELETE CASCADE
);