package com.payflow.payment.entity;

import com.payflow.payment.event.TransactionApprovedEvent;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @Column(name = "transaction_id")
    private UUID transactionId;

    @Column(name = "from_user_id", nullable = false)
    private Long fromUserId;

    @Column(name = "to_user_id", nullable = false)
    private Long toUserId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private PaymentStatus status;

    @Column(name = "failure_reason", length = 200)
    private String failureReason;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Version
    private Long version;

    protected Payment() {
        // required by JPA
    }

    private Payment(UUID transactionId, TransactionApprovedEvent event, PaymentStatus status, String failureReason) {
        this.transactionId = transactionId;
        this.fromUserId = event.fromUserId();
        this.toUserId = event.toUserId();
        this.amount = event.amount();
        this.status = status;
        this.failureReason = failureReason;
        this.createdAt = Instant.now();
    }

    public static Payment succeeded(UUID transactionId, TransactionApprovedEvent event) {
        return new Payment(transactionId, event, PaymentStatus.SUCCESS, null);
    }

    public static Payment failed(UUID transactionId, TransactionApprovedEvent event, String reason) {
        return new Payment(transactionId, event, PaymentStatus.FAILED, reason);
    }

    public UUID getTransactionId() { return transactionId; }
    public Long getFromUserId() { return fromUserId; }
    public Long getToUserId() { return toUserId; }
    public BigDecimal getAmount() { return amount; }
    public PaymentStatus getStatus() { return status; }
    public String getFailureReason() { return failureReason; }
    public Instant getCreatedAt() { return createdAt; }
}