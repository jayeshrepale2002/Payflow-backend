CREATE TABLE audit_logs (
    id               BIGSERIAL PRIMARY KEY,
    occurred_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    source_topic     VARCHAR(100) NOT NULL,
    source_partition INT NOT NULL,
    source_offset    BIGINT NOT NULL,
    entity_id        VARCHAR(64),
    action           VARCHAR(40) NOT NULL,
    actor            VARCHAR(100) NOT NULL,
    summary          VARCHAR(500) NOT NULL,
    payload          VARCHAR(4000),
    CONSTRAINT uq_audit_source UNIQUE (source_topic, source_partition, source_offset)
);

CREATE INDEX idx_audit_time ON audit_logs (occurred_at DESC);
CREATE INDEX idx_audit_entity ON audit_logs (entity_id, occurred_at);