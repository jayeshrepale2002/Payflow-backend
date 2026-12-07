package com.payflow.fraud.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {

    public static final String TXN_INITIATED = "txn.initiated";
    public static final String TXN_FRAUD_CHECKED = "txn.fraud-checked";

    @Bean
    NewTopic txnInitiatedTopic() {
        return TopicBuilder.name(TXN_INITIATED).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic txnFraudCheckedTopic() {
        return TopicBuilder.name(TXN_FRAUD_CHECKED).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic txnInitiatedDeadLetterTopic() {
        return TopicBuilder.name(TXN_INITIATED + ".DLT").partitions(3).replicas(1).build();
    }

    @Bean
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, Object> template) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(template);
        return new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 3L));
    }
}