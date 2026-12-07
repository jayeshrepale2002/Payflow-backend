package com.payflow.fraud.service;

import com.payflow.fraud.entity.FraudCheck;
import com.payflow.fraud.event.TransactionInitiatedEvent;
import com.payflow.fraud.repository.FraudCheckRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class FraudService {

    private static final BigDecimal AMOUNT_LIMIT = new BigDecimal("50000");
    private static final int MAX_PER_MINUTE = 3;
    private static final Duration WINDOW = Duration.ofSeconds(60);

    private final FraudCheckRepository checks;

    public FraudService(FraudCheckRepository checks) {
        this.checks = checks;
    }

    @Transactional
    public FraudCheck evaluate(TransactionInitiatedEvent event) {
        UUID transactionId = UUID.fromString(event.transactionId());

        // already checked (duplicate delivery or a retry)? return the saved verdict
        Optional<FraudCheck> existing = checks.findById(transactionId);
        if (existing.isPresent()) {
            return existing.get();
        }

        Instant txnTime = Instant.parse(event.createdAt());
        long earlier = checks.countByFromUserIdAndTxnCreatedAtBetween(
                event.fromUserId(), txnTime.minus(WINDOW), txnTime);

        FraudCheck check;
        if (event.amount().compareTo(AMOUNT_LIMIT) > 0) {
            check = FraudCheck.rejected(transactionId, event, txnTime,
                    "AMOUNT_LIMIT", "amount above " + AMOUNT_LIMIT.toPlainString());
        } else if (earlier + 1 > MAX_PER_MINUTE) {
            check = FraudCheck.rejected(transactionId, event, txnTime,
                    "VELOCITY", "more than " + MAX_PER_MINUTE + " payments in a minute");
        } else {
            check = FraudCheck.approved(transactionId, event, txnTime);
        }
        return checks.saveAndFlush(check);
    }
}