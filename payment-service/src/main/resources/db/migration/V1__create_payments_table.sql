CREATE TABLE payments (
    transaction_id UUID PRIMARY KEY,
    from_user_id   BIGINT NOT NULL,
    to_user_id     BIGINT NOT NULL,
    amount         NUMERIC(19, 2) NOT NULL,
    status         VARCHAR(10) NOT NULL,
    failure_reason VARCHAR(200),
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    version        BIGINT NOT NULL DEFAULT 0
);