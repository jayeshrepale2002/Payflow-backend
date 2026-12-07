package com.payflow.fraud.dto;

import com.payflow.fraud.entity.FraudCheck;

import java.math.BigDecimal;
import java.time.Instant;

public record FraudFlagResponse(
        String id,
        String transactionId,
        String userName,
        String rule,
        String detail,
        BigDecimal amount,
        Instant createdAt) {

    public static FraudFlagResponse from(FraudCheck check) {
        String transactionId = check.getTransactionId().toString();
        return new FraudFlagResponse(
                transactionId,
                transactionId,
                check.getFromName(),
                check.getRuleName(),
                check.getDetail(),
                check.getAmount(),
                check.getCheckedAt());
    }
}