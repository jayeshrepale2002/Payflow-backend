package com.payflow.transaction.event;

public record FraudCheckedEvent(
        String transactionId,
        boolean approved,
        String rule,
        String reason) { }