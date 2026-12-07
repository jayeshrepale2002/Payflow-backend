package com.payflow.transaction.service;

import com.payflow.transaction.client.UserSummary;
import com.payflow.transaction.dto.TransactionDtos.SendMoneyRequest;
import com.payflow.transaction.entity.Transaction;
import com.payflow.transaction.event.TransactionInitiatedEvent;
import com.payflow.transaction.exception.ApiException;
import com.payflow.transaction.repository.TransactionRepository;
import feign.FeignException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TransactionService {

    private final TransactionRepository txns;
    private final ReceiverLookupService receivers;
    private final TransactionTemplate tx;
    private final ApplicationEventPublisher events;

    public TransactionService(TransactionRepository txns, ReceiverLookupService receivers,
                              TransactionTemplate tx, ApplicationEventPublisher events) {
        this.txns = txns;
        this.receivers = receivers;
        this.tx = tx;
        this.events = events;
    }

    public Transaction initiate(Long userId, String senderName, String idempotencyKey, SendMoneyRequest req) {
        if (idempotencyKey.isBlank() || idempotencyKey.length() > 100) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Idempotency-Key must be 1 to 100 characters");
        }

        // 1. seen this key before? return the original payment, do nothing else
        Optional<Transaction> existing = txns.findByFromUserIdAndIdempotencyKey(userId, idempotencyKey);
        if (existing.isPresent()) {
            return existing.get();
        }

        // 2. the receiver must exist (answer comes from the cache, or from the user service)
        UserSummary receiver = findReceiver(req.receiverEmail());
        if (receiver.id().equals(userId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot send money to yourself");
        }

        // 3. save the payment as INITIATED and announce it
        try {
            return tx.execute(status -> {
                Transaction t = txns.saveAndFlush(new Transaction(
                        idempotencyKey, userId, senderName, receiver.id(), receiver.name(), req.amount()));
                events.publishEvent(TransactionInitiatedEvent.from(t));
                return t;
            });
        } catch (DataIntegrityViolationException e) {
            // two identical requests raced: the unique constraint stopped the second one
            return txns.findByFromUserIdAndIdempotencyKey(userId, idempotencyKey).orElseThrow(() -> e);
        }
    }

    @Transactional(readOnly = true)
    public List<Transaction> listFor(Long userId) {
        return txns.findByFromUserIdOrToUserIdOrderByCreatedAtDesc(userId, userId);
    }

    @Transactional(readOnly = true)
    public Transaction getFor(Long userId, UUID id) {
        return txns.findById(id)
                .filter(t -> t.getFromUserId().equals(userId) || t.getToUserId().equals(userId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Transaction not found"));
    }

    private UserSummary findReceiver(String email) {
        try {
            return receivers.lookup(email);
        } catch (FeignException.NotFound e) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Receiver not found");
        } catch (FeignException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Could not verify the receiver, please try again");
        }
    }
}