CREATE TABLE users (
    id         BIGSERIAL PRIMARY KEY,
    balance    DECIMAL(10, 2) NOT NULL CHECK (balance >= 0),
    created_at TIMESTAMP NOT NULL
);

