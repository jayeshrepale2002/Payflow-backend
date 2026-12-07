package com.payflow.fraud.event;

import com.payflow.fraud.entity.Decision;
import com.payflow.fraud.entity.FraudCheck;

public record FraudCheckedEvent(
        String transactionId,
        boolean approved,
        String rule,
        String reason) {

    public static FraudCheckedEvent from(FraudCheck check) {
        boolean approved = check.getDecision() == Decision.APPROVED;
        return new FraudCheckedEvent(
                check.getTransactionId().toString(),
                approved,
                check.getRuleName(),
                approved ? null : "Blocked by fraud rules: " + check.getDetail());
    }
}