package com.payflow.transaction.event;

public record PaymentResultEvent(
        String transactionId,
        boolean success,
        String reason) { }