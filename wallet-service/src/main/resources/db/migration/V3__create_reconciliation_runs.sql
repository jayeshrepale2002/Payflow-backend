CREATE TABLE reconciliation_runs (
    id              BIGSERIAL PRIMARY KEY,
    ran_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    wallets_checked INT NOT NULL,
    mismatches      INT NOT NULL,
    details         VARCHAR(2000)
);