package com.payflow.payment.event;

import java.math.BigDecimal;

public record TransactionApprovedEvent(
        String transactionId,
        Long fromUserId,
        String fromName,
        Long toUserId,
        String toName,
        BigDecimal amount) { }