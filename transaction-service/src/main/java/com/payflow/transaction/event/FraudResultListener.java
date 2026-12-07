package com.payflow.transaction.event;

import com.payflow.transaction.config.KafkaConfig;
import com.payflow.transaction.service.FraudResultService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class FraudResultListener {

    private static final Logger log = LoggerFactory.getLogger(FraudResultListener.class);

    private final FraudResultService service;

    public FraudResultListener(FraudResultService service) {
        this.service = service;
    }

    @KafkaListener(topics = KafkaConfig.TXN_FRAUD_CHECKED)
    public void onFraudChecked(FraudCheckedEvent event) {
        log.info("Received {} for {} (approved={})",
                KafkaConfig.TXN_FRAUD_CHECKED, event.transactionId(), event.approved());
        service.apply(event);
    }
}