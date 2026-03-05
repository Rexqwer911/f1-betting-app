CREATE TABLE outcomes (
    session_id        VARCHAR(255) PRIMARY KEY,
    winner_driver_id  VARCHAR(255) NOT NULL,
    processed_at      TIMESTAMP    NOT NULL
);

