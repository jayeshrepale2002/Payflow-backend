package com.payflow.transaction.job;

import com.payflow.transaction.entity.Transaction;
import com.payflow.transaction.entity.TxnStatus;
import com.payflow.transaction.event.TransactionApprovedEvent;
import com.payflow.transaction.event.TransactionInitiatedEvent;
import com.payflow.transaction.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
public class StuckPaymentRecoveryJob {

    private static final Logger log = LoggerFactory.getLogger(StuckPaymentRecoveryJob.class);

    // a payment normally finishes in seconds, so 2 minutes means something got lost
    private static final Duration MIN_AGE = Duration.ofMinutes(2);
    // older than this: do not touch automatically, a person should look
    private static final Duration MAX_AGE = Duration.ofMinutes(60);

    private final TransactionRepository txns;
    private final ApplicationEventPublisher events;
    private final TransactionTemplate tx;

    public StuckPaymentRecoveryJob(TransactionRepository txns, ApplicationEventPublisher events,
                                   TransactionTemplate tx) {
        this.txns = txns;
        this.events = events;
        this.tx = tx;
    }

    @Scheduled(fixedDelayString = "${app.recovery.interval-ms:60000}", initialDelay = 30000)
    public void recover() {
        Instant now = Instant.now();
        Instant oldest = now.minus(MAX_AGE);
        Instant newest = now.minus(MIN_AGE);

        // lost "initiated" message: the fraud check never started
        for (Transaction t : txns.findByStatusAndCreatedAtBetween(TxnStatus.INITIATED, oldest, newest)) {
            log.warn("Recovering payment {} stuck in INITIATED: sending txn.initiated again", t.getId());
            tx.executeWithoutResult(status -> events.publishEvent(TransactionInitiatedEvent.from(t)));
        }

        // lost "approved" message: the money was never moved
        for (Transaction t : txns.findByStatusAndCreatedAtBetween(TxnStatus.PENDING, oldest, newest)) {
            log.warn("Recovering payment {} stuck in PENDING: sending txn.approved again", t.getId());
            tx.executeWithoutResult(status -> events.publishEvent(TransactionApprovedEvent.from(t)));
        }

        long tooOld = txns.countByStatusInAndCreatedAtBefore(
                List.of(TxnStatus.INITIATED, TxnStatus.PENDING), oldest);
        if (tooOld > 0) {
            log.warn("{} payment(s) older than 60 minutes are still INITIATED or PENDING and need a manual look", tooOld);
        }
    }
}