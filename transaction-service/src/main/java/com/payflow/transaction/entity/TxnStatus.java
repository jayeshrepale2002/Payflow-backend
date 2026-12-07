package com.payflow.transaction.entity;

import java.util.Map;
import java.util.Set;

public enum TxnStatus {
    INITIATED, FRAUD_CHECK, PENDING, SUCCESS, FAILED, REVERSED;

    private static final Map<TxnStatus, Set<TxnStatus>> ALLOWED = Map.of(
            INITIATED, Set.of(FRAUD_CHECK, FAILED),
            FRAUD_CHECK, Set.of(PENDING, FAILED),
            PENDING, Set.of(SUCCESS, FAILED),
            SUCCESS, Set.of(REVERSED),
            FAILED, Set.of(),
            REVERSED, Set.of());

    public boolean canMoveTo(TxnStatus next) {
        return ALLOWED.get(this).contains(next);
    }
}