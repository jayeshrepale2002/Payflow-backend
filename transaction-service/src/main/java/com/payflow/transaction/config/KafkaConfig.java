package com.payflow.transaction.config;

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
    public static final String TXN_APPROVED = "txn.approved";
    public static final String TXN_PAYMENT_RESULT = "txn.payment-result";

    @Bean
    NewTopic txnInitiatedTopic() {
        return TopicBuilder.name(TXN_INITIATED).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic txnFraudCheckedTopic() {
        return TopicBuilder.name(TXN_FRAUD_CHECKED).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic txnFraudCheckedDeadLetterTopic() {
        return TopicBuilder.name(TXN_FRAUD_CHECKED + ".DLT").partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic txnApprovedTopic() {
        return TopicBuilder.name(TXN_APPROVED).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic txnPaymentResultTopic() {
        return TopicBuilder.name(TXN_PAYMENT_RESULT).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic txnPaymentResultDeadLetterTopic() {
        return TopicBuilder.name(TXN_PAYMENT_RESULT + ".DLT").partitions(3).replicas(1).build();
    }

    @Bean
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, Object> template) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(template);
        return new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 3L));
    }
}