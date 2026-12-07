package com.payflow.fraud.event;

import java.math.BigDecimal;

public record TransactionInitiatedEvent(
        String transactionId,
        Long fromUserId,
        String fromName,
        Long toUserId,
        String toName,
        BigDecimal amount,
        String createdAt) { }