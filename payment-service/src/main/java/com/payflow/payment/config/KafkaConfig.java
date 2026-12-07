package com.payflow.payment.config;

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

    public static final String TXN_APPROVED = "txn.approved";
    public static final String TXN_PAYMENT_RESULT = "txn.payment-result";

    @Bean
    NewTopic txnApprovedTopic() {
        return TopicBuilder.name(TXN_APPROVED).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic txnPaymentResultTopic() {
        return TopicBuilder.name(TXN_PAYMENT_RESULT).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic txnApprovedDeadLetterTopic() {
        return TopicBuilder.name(TXN_APPROVED + ".DLT").partitions(3).replicas(1).build();
    }

    @Bean
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, Object> template) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(template);

        // keep trying for about a minute (12 tries, 5 seconds apart), so a short Wallet outage can heal
        DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, new FixedBackOff(5000L, 12L));

        // broken data will never work, so don't wait: send it to the dead-letter box at once
        handler.addNotRetryableExceptions(IllegalArgumentException.class);
        return handler;
    }
}