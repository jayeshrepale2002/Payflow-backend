package com.payflow.transaction.event;

import com.payflow.transaction.config.KafkaConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class TransactionEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(TransactionEventPublisher.class);

    private final KafkaTemplate<String, Object> kafka;

    public TransactionEventPublisher(KafkaTemplate<String, Object> kafka) {
        this.kafka = kafka;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onInitiated(TransactionInitiatedEvent event) {
        publish(KafkaConfig.TXN_INITIATED, event.transactionId(), event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onApproved(TransactionApprovedEvent event) {
        publish(KafkaConfig.TXN_APPROVED, event.transactionId(), event);
    }

    private void publish(String topic, String key, Object event) {
        kafka.send(topic, key, event).whenComplete((result, error) -> {
            if (error != null) {
                log.error("Failed to publish {} for {}", topic, key, error);
            } else {
                log.info("Published {} for {} (partition {}, offset {})", topic, key,
                        result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
            }
        });
    }
}