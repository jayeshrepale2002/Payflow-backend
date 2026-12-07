CREATE TABLE notifications (
    id             BIGSERIAL PRIMARY KEY,
    transaction_id UUID NOT NULL,
    user_id        BIGINT NOT NULL,
    channel        VARCHAR(10) NOT NULL,
    message        VARCHAR(300) NOT NULL,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_notification UNIQUE (transaction_id, user_id, channel)
);