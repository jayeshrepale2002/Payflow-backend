package com.payflow.transaction.event;

import com.payflow.transaction.entity.Transaction;

import java.math.BigDecimal;

public record TransactionApprovedEvent(
        String transactionId,
        Long fromUserId,
        String fromName,
        Long toUserId,
        String toName,
        BigDecimal amount) {

    public static TransactionApprovedEvent from(Transaction t) {
        return new TransactionApprovedEvent(
                t.getId().toString(),
                t.getFromUserId(), t.getFromName(),
                t.getToUserId(), t.getToName(),
                t.getAmount());
    }
}