package com.payflow.audit.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.payflow.audit.config.KafkaConfig;
import com.payflow.audit.entity.AuditLog;
import com.payflow.audit.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private record Entry(String action, String actor, String summary) { }

    private final AuditLogRepository logs;
    private final ObjectMapper mapper;

    public AuditService(AuditLogRepository logs, ObjectMapper mapper) {
        this.logs = logs;
        this.mapper = mapper;
    }

    @Transactional
    public void record(String topic, int partition, long offset, long timestampMillis, String key, String json) {
        // already written? then skip, so a repeated message never makes a second line
        if (logs.existsBySourceTopicAndSourcePartitionAndSourceOffset(topic, partition, offset)) {
            return;
        }

        JsonNode node = parse(json);
        Entry entry = describe(topic, node);

        logs.save(new AuditLog(
                Instant.ofEpochMilli(timestampMillis),
                topic, partition, offset,
                key,
                entry.action(), entry.actor(), shorten(entry.summary(), 500),
                shorten(json, 4000)));

        log.info("Audit: {} | {} | {}", entry.action(), entry.actor(), entry.summary());
    }

    private Entry describe(String topic, JsonNode n) {
        String from = n.path("fromName").asText("unknown");
        String to = n.path("toName").asText("unknown");
        String amount = n.path("amount").asText("?");

        return switch (topic) {
            case KafkaConfig.TXN_INITIATED -> new Entry("PAYMENT_CREATED", from,
                    from + " created a payment of INR " + amount + " to " + to);

            case KafkaConfig.TXN_FRAUD_CHECKED -> n.path("approved").asBoolean(false)
                    ? new Entry("FRAUD_APPROVED", "fraud-service", "Fraud check approved the payment")
                    : new Entry("FRAUD_REJECTED", "fraud-service",
                            "Fraud check rejected the payment (" + n.path("rule").asText("-") + "): "
                                    + n.path("reason").asText("no reason given"));

            case KafkaConfig.TXN_APPROVED -> new Entry("PAYMENT_APPROVED", "transaction-service",
                    "Payment of INR " + amount + " from " + from + " to " + to + " was approved for processing");

            case KafkaConfig.TXN_PAYMENT_RESULT -> n.path("success").asBoolean(false)
                    ? new Entry("PAYMENT_SUCCEEDED", "payment-service",
                            "INR " + amount + " moved from " + from + " to " + to)
                    : new Entry("PAYMENT_FAILED", "payment-service",
                            "Payment failed: " + n.path("reason").asText("no reason given"));

            default -> new Entry("UNKNOWN_EVENT", "system", "Event from " + topic);
        };
    }

    private JsonNode parse(String json) {
        try {
            return mapper.readTree(json);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Message is not valid JSON", e);
        }
    }

    private static String shorten(String text, int max) {
        if (text == null) {
            return null;
        }
        return text.length() <= max ? text : text.substring(0, max);
    }
}