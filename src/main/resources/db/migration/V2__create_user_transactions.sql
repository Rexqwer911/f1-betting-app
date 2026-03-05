CREATE TABLE user_transactions (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT         NOT NULL REFERENCES users (id),
    type         VARCHAR(20)    NOT NULL,
    amount       DECIMAL(10, 2) NOT NULL,
    balance_after DECIMAL(10, 2) NOT NULL,
    reference_id VARCHAR(255),
    created_at   TIMESTAMP      NOT NULL
);

CREATE INDEX idx_user_transactions_user_id ON user_transactions (user_id);

