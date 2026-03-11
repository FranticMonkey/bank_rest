CREATE TABLE cards (
                       id BIGSERIAL PRIMARY KEY,
                       card_number VARCHAR(255) NOT NULL UNIQUE,
                       owner_name VARCHAR(100) NOT NULL,
                       expiry_date VARCHAR(5) NOT NULL,
                       status VARCHAR(20) NOT NULL,
                       balance DECIMAL(12,2) NOT NULL,
                       user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE
);