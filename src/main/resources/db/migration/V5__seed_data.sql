-- =============================================================================
-- V5__seed_data.sql — Development seed data
-- Real sessions and drivers from the 2024 season (OpenF1 API)
-- =============================================================================

-- =============================================================================
-- USERS (3 users with different balances)
-- =============================================================================

INSERT INTO users (balance, created_at) VALUES
    (245.50, '2024-02-29 10:00:00'),   -- id=1  active bettor
    (80.00,  '2024-03-01 14:30:00'),   -- id=2  newcomer
    (0.00,   '2024-03-10 09:15:00');   -- id=3  spent entire balance

-- =============================================================================
-- USER TRANSACTIONS (full history for each user)
--
-- User 1: deposit 100 → bet -50 → win +150 → bet -50 → win +100 → bet -4.50 = 245.50
-- User 2: deposit 100 → bet -20 = 80.00
-- User 3: deposit 100 → bet -50 → bet -50 = 0.00
-- =============================================================================

-- User 1
INSERT INTO user_transactions (user_id, type, amount, balance_after, reference_id, created_at) VALUES
    (1, 'DEPOSIT',    100.00, 100.00, NULL,  '2024-02-29 10:00:01'),
    (1, 'BET_DEBIT',   50.00,  50.00, '1',  '2024-03-02 11:00:00'),
    (1, 'BET_CREDIT', 150.00, 200.00, '1',  '2024-03-02 17:30:00'),
    (1, 'BET_DEBIT',   50.00, 150.00, '2',  '2024-03-09 12:00:00'),
    (1, 'BET_CREDIT', 100.00, 250.00, '2',  '2024-03-09 15:45:00'),
    (1, 'BET_DEBIT',    4.50, 245.50, '3',  '2024-03-23 10:30:00');

-- User 2
INSERT INTO user_transactions (user_id, type, amount, balance_after, reference_id, created_at) VALUES
    (2, 'DEPOSIT',   100.00, 100.00, NULL,  '2024-03-01 14:30:01'),
    (2, 'BET_DEBIT',  20.00,  80.00, '4',  '2024-03-23 11:00:00');

-- User 3
INSERT INTO user_transactions (user_id, type, amount, balance_after, reference_id, created_at) VALUES
    (3, 'DEPOSIT',   100.00, 100.00, NULL,  '2024-03-10 09:15:01'),
    (3, 'BET_DEBIT',  50.00,  50.00, '5',  '2024-03-23 09:00:00'),
    (3, 'BET_DEBIT',  50.00,   0.00, '6',  '2024-03-23 09:05:00');

-- =============================================================================
-- OUTCOMES
-- Real OpenF1 2024 data:
--   session_key 9158 — Bahrain GP Race,       winner VER
--   session_key 9165 — Saudi Arabia GP Race,  winner VER
-- =============================================================================

INSERT INTO outcomes (session_id, winner_driver_id, processed_at) VALUES
    ('9158', 'VER', '2024-03-02 17:00:00'),
    ('9165', 'VER', '2024-03-09 15:45:00');

-- =============================================================================
-- BETS
-- Closed sessions: 9158 (Bahrain), 9165 (Saudi Arabia)
-- Open session:    9197 (Australian GP Race 2024) — outcome not registered,
--                  bets can be placed and a winner can be registered
-- =============================================================================

INSERT INTO bets (user_id, session_id, driver_id, odds, amount, status, created_at) VALUES
    -- Bahrain GP (closed, VER won)
    (1, '9158', 'VER', 3, 50.00, 'WON',     '2024-03-02 11:00:00'),   -- id=1
    (3, '9158', 'HAM', 2, 50.00, 'LOST',    '2024-03-02 11:30:00'),   -- id=5

    -- Saudi Arabia GP (closed, VER won)
    (1, '9165', 'VER', 2, 50.00, 'WON',     '2024-03-09 12:00:00'),   -- id=2
    (3, '9165', 'NOR', 4, 50.00, 'LOST',    '2024-03-09 12:05:00'),   -- id=6

    -- Australian GP (open — PENDING, available for testing)
    (1, '9197', 'NOR', 3,  4.50, 'PENDING', '2024-03-23 10:30:00'),   -- id=3
    (2, '9197', 'VER', 4, 20.00, 'PENDING', '2024-03-23 11:00:00');   -- id=4

