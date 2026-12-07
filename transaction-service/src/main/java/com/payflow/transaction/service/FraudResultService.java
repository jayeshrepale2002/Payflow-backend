package com.payflow.transaction.service;

import com.payflow.transaction.entity.Transaction;
import com.payflow.transaction.entity.TxnStatus;
import com.payflow.transaction.event.FraudCheckedEvent;
import com.payflow.transaction.event.TransactionApprovedEvent;
import com.payflow.transaction.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class FraudResultService {

    private static final Logger log = LoggerFactory.getLogger(FraudResultService.class);

    private final TransactionRepository txns;
    private final ApplicationEventPublisher events;

    public FraudResultService(TransactionRepository txns, ApplicationEventPublisher events) {
        this.txns = txns;
        this.events = events;
    }

    @Transactional
    public void apply(FraudCheckedEvent event) {
        Transaction t = txns.findById(UUID.fromString(event.transactionId()))
                .orElseThrow(() -> new IllegalStateException("Unknown transaction " + event.transactionId()));

        // only a payment still waiting for its fraud verdict may move; otherwise it's a duplicate
        if (t.getStatus() != TxnStatus.INITIATED) {
            log.info("Ignoring fraud result for {}: already {}", t.getId(), t.getStatus());
            return;
        }

        t.transitionTo(TxnStatus.FRAUD_CHECK, null);
        if (event.approved()) {
            t.transitionTo(TxnStatus.PENDING, null);
            events.publishEvent(TransactionApprovedEvent.from(t));
        } else {
            t.transitionTo(TxnStatus.FAILED, event.reason());
        }
        log.info("Transaction {} is now {}", t.getId(), t.getStatus());
    }
}