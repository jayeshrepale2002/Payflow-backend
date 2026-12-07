package com.payflow.transaction.entity;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class TxnStatusTest {

    @ParameterizedTest
    @CsvSource({
            "INITIATED, FRAUD_CHECK",
            "INITIATED, FAILED",
            "FRAUD_CHECK, PENDING",
            "FRAUD_CHECK, FAILED",
            "PENDING, SUCCESS",
            "PENDING, FAILED",
            "SUCCESS, REVERSED"
    })
    void allowedMovesAreAllowed(TxnStatus from, TxnStatus to) {
        assertThat(from.canMoveTo(to)).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
            "INITIATED, SUCCESS",
            "INITIATED, PENDING",
            "FRAUD_CHECK, SUCCESS",
            "PENDING, FRAUD_CHECK",
            "FAILED, SUCCESS",
            "FAILED, PENDING",
            "SUCCESS, FAILED",
            "REVERSED, SUCCESS"
    })
    void forbiddenMovesAreRefused(TxnStatus from, TxnStatus to) {
        assertThat(from.canMoveTo(to)).isFalse();
    }
}