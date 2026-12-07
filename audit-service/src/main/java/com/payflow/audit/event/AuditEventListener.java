package com.payflow.audit.event;

import com.payflow.audit.config.KafkaConfig;
import com.payflow.audit.service.AuditService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class AuditEventListener {

    private final AuditService audit;

    public AuditEventListener(AuditService audit) {
        this.audit = audit;
    }

    @KafkaListener(topics = {
            KafkaConfig.TXN_INITIATED,
            KafkaConfig.TXN_FRAUD_CHECKED,
            KafkaConfig.TXN_APPROVED,
            KafkaConfig.TXN_PAYMENT_RESULT})
    public void onEvent(ConsumerRecord<String, String> record) {
        audit.record(record.topic(), record.partition(), record.offset(),
                record.timestamp(), record.key(), record.value());
    }
}