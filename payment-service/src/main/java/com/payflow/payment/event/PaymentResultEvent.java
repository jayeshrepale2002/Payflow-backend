package com.payflow.payment.event;

import com.payflow.payment.entity.Payment;
import com.payflow.payment.entity.PaymentStatus;

import java.math.BigDecimal;

public record PaymentResultEvent(
        String transactionId,
        boolean success,
        String reason,
        Long fromUserId,
        String fromName,
        Long toUserId,
        String toName,
        BigDecimal amount) {

    public static PaymentResultEvent from(Payment payment, TransactionApprovedEvent approved) {
        return new PaymentResultEvent(
                payment.getTransactionId().toString(),
                payment.getStatus() == PaymentStatus.SUCCESS,
                payment.getFailureReason(),
                approved.fromUserId(), approved.fromName(),
                approved.toUserId(), approved.toName(),
                approved.amount());
    }
}