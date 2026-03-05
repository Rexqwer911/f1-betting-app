CREATE TABLE bets (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT         NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    session_id VARCHAR(255)   NOT NULL,
    driver_id  VARCHAR(255)   NOT NULL,
    odds       INT            NOT NULL CHECK (odds IN (2, 3, 4)),
    amount     DECIMAL(10, 2) NOT NULL CHECK (amount > 0),
    status     VARCHAR(20)    NOT NULL,
    created_at TIMESTAMP      NOT NULL
);

CREATE INDEX idx_bets_session_status ON bets (session_id, status);
CREATE INDEX idx_bets_user_id ON bets (user_id);

