package com.payflow.transaction.event;

import com.payflow.transaction.entity.Transaction;

import java.math.BigDecimal;

public record TransactionInitiatedEvent(
        String transactionId,
        Long fromUserId,
        String fromName,
        Long toUserId,
        String toName,
        BigDecimal amount,
        String createdAt) {

    public static TransactionInitiatedEvent from(Transaction t) {
        return new TransactionInitiatedEvent(
                t.getId().toString(),
                t.getFromUserId(), t.getFromName(),
                t.getToUserId(), t.getToName(),
                t.getAmount(),
                t.getCreatedAt().toString());
    }
}