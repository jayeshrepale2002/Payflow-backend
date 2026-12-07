CREATE TABLE fraud_checks (
    transaction_id UUID PRIMARY KEY,
    from_user_id   BIGINT NOT NULL,
    from_name      VARCHAR(100) NOT NULL,
    amount         NUMERIC(19, 2) NOT NULL,
    txn_created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    decision       VARCHAR(10) NOT NULL,
    rule_name      VARCHAR(30),
    detail         VARCHAR(200),
    checked_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    version        BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_fraud_user_time ON fraud_checks (from_user_id, txn_created_at);
CREATE INDEX idx_fraud_decision ON fraud_checks (decision, checked_at DESC);