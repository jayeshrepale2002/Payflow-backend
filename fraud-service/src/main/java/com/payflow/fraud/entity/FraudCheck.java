package com.payflow.fraud.entity;

import com.payflow.fraud.event.TransactionInitiatedEvent;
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
@Table(name = "fraud_checks")
public class FraudCheck {

    @Id
    @Column(name = "transaction_id")
    private UUID transactionId;

    @Column(name = "from_user_id", nullable = false)
    private Long fromUserId;

    @Column(name = "from_name", nullable = false, length = 100)
    private String fromName;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "txn_created_at", nullable = false)
    private Instant txnCreatedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Decision decision;

    @Column(name = "rule_name", length = 30)
    private String ruleName;

    @Column(length = 200)
    private String detail;

    @Column(name = "checked_at", nullable = false)
    private Instant checkedAt;

    @Version
    private Long version;

    protected FraudCheck() {
        // required by JPA
    }

    private FraudCheck(UUID transactionId, TransactionInitiatedEvent event, Instant txnCreatedAt,
                       Decision decision, String ruleName, String detail) {
        this.transactionId = transactionId;
        this.fromUserId = event.fromUserId();
        this.fromName = event.fromName();
        this.amount = event.amount();
        this.txnCreatedAt = txnCreatedAt;
        this.decision = decision;
        this.ruleName = ruleName;
        this.detail = detail;
        this.checkedAt = Instant.now();
    }

    public static FraudCheck approved(UUID transactionId, TransactionInitiatedEvent event, Instant txnCreatedAt) {
        return new FraudCheck(transactionId, event, txnCreatedAt, Decision.APPROVED, null, null);
    }

    public static FraudCheck rejected(UUID transactionId, TransactionInitiatedEvent event, Instant txnCreatedAt,
                                      String ruleName, String detail) {
        return new FraudCheck(transactionId, event, txnCreatedAt, Decision.REJECTED, ruleName, detail);
    }

    public UUID getTransactionId() { return transactionId; }
    public Long getFromUserId() { return fromUserId; }
    public String getFromName() { return fromName; }
    public BigDecimal getAmount() { return amount; }
    public Instant getTxnCreatedAt() { return txnCreatedAt; }
    public Decision getDecision() { return decision; }
    public String getRuleName() { return ruleName; }
    public String getDetail() { return detail; }
    public Instant getCheckedAt() { return checkedAt; }
}