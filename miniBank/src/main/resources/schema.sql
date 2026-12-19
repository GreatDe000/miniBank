SELECT pg_advisory_xact_lock(18713, 1);

CREATE SEQUENCE IF NOT EXISTS bank_account_number_seq;

CREATE TABLE IF NOT EXISTS bank_users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name TEXT NOT NULL,
    phone_number TEXT NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS bank_accounts (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES bank_users (id),
    account_number TEXT NOT NULL UNIQUE,
    balance NUMERIC NOT NULL CHECK (
        balance >= 0 AND balance = round(balance, 2)
        ),
    status TEXT NOT NULL CHECK (
        status IN ('ACTIVE', 'BLOCKED', 'CLOSED')
        ),
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS bank_transactions (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    from_account_id BIGINT REFERENCES bank_accounts (id),
    to_account_id BIGINT REFERENCES bank_accounts (id),
    amount NUMERIC NOT NULL CHECK (
        amount > 0 AND amount = round(amount, 2)
        ),
    type TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CHECK (
        (type = 'DEPOSIT' AND from_account_id IS NULL
            AND to_account_id IS NOT NULL)
            OR
        (type = 'WITHDRAWAL' AND from_account_id IS NOT NULL
            AND to_account_id IS NULL)
            OR
        (type = 'TRANSFER' AND from_account_id IS NOT NULL
            AND to_account_id IS NOT NULL
            AND from_account_id <> to_account_id)
        )
);

CREATE INDEX IF NOT EXISTS bank_accounts_user_idx
    ON bank_accounts (user_id);

CREATE INDEX IF NOT EXISTS bank_transactions_from_idx
    ON bank_transactions (from_account_id);

CREATE INDEX IF NOT EXISTS bank_transactions_to_idx
    ON bank_transactions (to_account_id);