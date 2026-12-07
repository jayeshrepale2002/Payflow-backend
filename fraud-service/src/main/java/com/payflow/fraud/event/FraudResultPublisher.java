package com.payflow.fraud.event;

import com.payflow.fraud.config.KafkaConfig;
import com.payflow.fraud.entity.FraudCheck;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class FraudResultPublisher {

    private static final Logger log = LoggerFactory.getLogger(FraudResultPublisher.class);

    private final KafkaTemplate<String, Object> kafka;

    public FraudResultPublisher(KafkaTemplate<String, Object> kafka) {
        this.kafka = kafka;
    }

    public void publish(FraudCheck check) {
        FraudCheckedEvent event = FraudCheckedEvent.from(check);
        try {
            SendResult<String, Object> result = kafka
                    .send(KafkaConfig.TXN_FRAUD_CHECKED, event.transactionId(), event)
                    .get(5, TimeUnit.SECONDS);
            log.info("Published {} for {} (approved={}, partition {}, offset {})",
                    KafkaConfig.TXN_FRAUD_CHECKED, event.transactionId(), event.approved(),
                    result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while publishing the fraud result", e);
        } catch (ExecutionException | TimeoutException e) {
            throw new IllegalStateException("Could not publish the fraud result", e);
        }
    }
}