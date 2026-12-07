CREATE TABLE transactions (
    id              UUID PRIMARY KEY,
    idempotency_key VARCHAR(100) NOT NULL,
    from_user_id    BIGINT NOT NULL,
    to_user_id      BIGINT NOT NULL,
    from_name       VARCHAR(100) NOT NULL,
    to_name         VARCHAR(100) NOT NULL,
    amount          NUMERIC(19, 2) NOT NULL CHECK (amount > 0),
    status          VARCHAR(20) NOT NULL,
    failure_reason  VARCHAR(200),
    version         BIGINT NOT NULL DEFAULT 0,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_txn_idempotency UNIQUE (from_user_id, idempotency_key)
);

CREATE INDEX idx_txn_from ON transactions (from_user_id, created_at DESC);
CREATE INDEX idx_txn_to ON transactions (to_user_id, created_at DESC);