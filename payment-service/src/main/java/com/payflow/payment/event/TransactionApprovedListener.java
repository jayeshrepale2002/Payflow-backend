package com.payflow.payment.event;

import com.payflow.payment.config.KafkaConfig;
import com.payflow.payment.entity.Payment;
import com.payflow.payment.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionApprovedListener {

    private static final Logger log = LoggerFactory.getLogger(TransactionApprovedListener.class);

    private final PaymentService service;
    private final PaymentResultPublisher publisher;

    public TransactionApprovedListener(PaymentService service, PaymentResultPublisher publisher) {
        this.service = service;
        this.publisher = publisher;
    }

    @KafkaListener(topics = KafkaConfig.TXN_APPROVED)
    public void onApproved(TransactionApprovedEvent event) {
        log.info("Received {} for {}", KafkaConfig.TXN_APPROVED, event.transactionId());
        Payment payment = service.process(event);
        publisher.publish(payment, event);
    }
}