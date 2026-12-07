package com.payflow.fraud.event;

import com.payflow.fraud.config.KafkaConfig;
import com.payflow.fraud.entity.FraudCheck;
import com.payflow.fraud.service.FraudService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionInitiatedListener {

    private static final Logger log = LoggerFactory.getLogger(TransactionInitiatedListener.class);

    private final FraudService fraud;
    private final FraudResultPublisher publisher;

    public TransactionInitiatedListener(FraudService fraud, FraudResultPublisher publisher) {
        this.fraud = fraud;
        this.publisher = publisher;
    }

    @KafkaListener(topics = KafkaConfig.TXN_INITIATED)
    public void onInitiated(TransactionInitiatedEvent event) {
        log.info("Received {} for {}", KafkaConfig.TXN_INITIATED, event.transactionId());
        FraudCheck check = fraud.evaluate(event);
        publisher.publish(check);
    }
}