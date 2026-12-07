ALTER TABLE ledger_entries ADD COLUMN reference VARCHAR(64);

CREATE UNIQUE INDEX uq_ledger_wallet_type_reference
    ON ledger_entries (wallet_id, type, reference)
    WHERE reference IS NOT NULL;