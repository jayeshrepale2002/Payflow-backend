CREATE TABLE settlement_reports (
    id                BIGSERIAL PRIMARY KEY,
    report_date       DATE NOT NULL UNIQUE,
    total_count       BIGINT NOT NULL,
    success_count     BIGINT NOT NULL,
    failed_count      BIGINT NOT NULL,
    in_progress_count BIGINT NOT NULL,
    success_volume    NUMERIC(19, 2) NOT NULL,
    generated_at      TIMESTAMP WITH TIME ZONE NOT NULL
);