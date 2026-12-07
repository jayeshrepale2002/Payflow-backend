package com.payflow.payment.event;

import com.payflow.payment.config.KafkaConfig;
import com.payflow.payment.entity.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class PaymentResultPublisher {

    private static final Logger log = LoggerFactory.getLogger(PaymentResultPublisher.class);

    private final KafkaTemplate<String, Object> kafka;

    public PaymentResultPublisher(KafkaTemplate<String, Object> kafka) {
        this.kafka = kafka;
    }

    public void publish(Payment payment, TransactionApprovedEvent approved) {
        PaymentResultEvent event = PaymentResultEvent.from(payment, approved);
        try {
            SendResult<String, Object> result = kafka
                    .send(KafkaConfig.TXN_PAYMENT_RESULT, event.transactionId(), event)
                    .get(5, TimeUnit.SECONDS);
            log.info("Published {} for {} (success={}, partition {}, offset {})",
                    KafkaConfig.TXN_PAYMENT_RESULT, event.transactionId(), event.success(),
                    result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while publishing the payment result", e);
        } catch (ExecutionException | TimeoutException e) {
            throw new IllegalStateException("Could not publish the payment result", e);
        }
    }
}