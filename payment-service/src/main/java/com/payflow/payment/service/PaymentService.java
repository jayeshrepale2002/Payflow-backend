package com.payflow.payment.service;

import com.payflow.payment.client.TransferRequest;
import com.payflow.payment.client.WalletGateway;
import com.payflow.payment.entity.Payment;
import com.payflow.payment.event.TransactionApprovedEvent;
import com.payflow.payment.repository.PaymentRepository;
import feign.FeignException;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository payments;
    private final WalletGateway wallet;

    public PaymentService(PaymentRepository payments, WalletGateway wallet) {
        this.payments = payments;
        this.wallet = wallet;
    }

    public Payment process(TransactionApprovedEvent event) {
        UUID id = UUID.fromString(event.transactionId());

        // already handled? give back what we saved, so repeat messages are harmless
        Optional<Payment> existing = payments.findById(id);
        if (existing.isPresent()) {
            return existing.get();
        }

        Payment payment;
        try {
            wallet.transfer(new TransferRequest(
                    event.fromUserId(), event.toUserId(), event.amount(), event.transactionId()));
            payment = Payment.succeeded(id, event);
        } catch (FeignException.Conflict e) {
            // the wallet said 409: not enough money. This is a normal "no", not a crash.
            payment = Payment.failed(id, event, "Insufficient balance");
        }

        return payments.saveAndFlush(payment);
    }
}