package com.payflow.notification.event;

import java.math.BigDecimal;

public record PaymentResultEvent(
        String transactionId,
        boolean success,
        String reason,
        Long fromUserId,
        String fromName,
        Long toUserId,
        String toName,
        BigDecimal amount) { }