package com.payflow.transaction.service;

import com.payflow.transaction.entity.Transaction;
import com.payflow.transaction.entity.TxnStatus;
import com.payflow.transaction.event.PaymentResultEvent;
import com.payflow.transaction.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PaymentResultService {

    private static final Logger log = LoggerFactory.getLogger(PaymentResultService.class);

    private final TransactionRepository txns;

    public PaymentResultService(TransactionRepository txns) {
        this.txns = txns;
    }

    @Transactional
    public void apply(PaymentResultEvent event) {
        Transaction t = txns.findById(UUID.fromString(event.transactionId()))
                .orElseThrow(() -> new IllegalStateException("Unknown transaction " + event.transactionId()));

        // only a PENDING payment can be finished; anything else means this is a repeat message
        if (t.getStatus() != TxnStatus.PENDING) {
            log.info("Ignoring payment result for {}: already {}", t.getId(), t.getStatus());
            return;
        }

        if (event.success()) {
            t.transitionTo(TxnStatus.SUCCESS, null);
        } else {
            t.transitionTo(TxnStatus.FAILED, event.reason());
        }
        log.info("Transaction {} is now {}", t.getId(), t.getStatus());
    }
}