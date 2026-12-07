package com.payflow.audit.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant occurredAt;

    @Column(name = "source_topic", nullable = false, updatable = false, length = 100)
    private String sourceTopic;

    @Column(name = "source_partition", nullable = false, updatable = false)
    private int sourcePartition;

    @Column(name = "source_offset", nullable = false, updatable = false)
    private long sourceOffset;

    @Column(name = "entity_id", updatable = false, length = 64)
    private String entityId;

    @Column(nullable = false, updatable = false, length = 40)
    private String action;

    @Column(nullable = false, updatable = false, length = 100)
    private String actor;

    @Column(nullable = false, updatable = false, length = 500)
    private String summary;

    @Column(updatable = false, length = 4000)
    private String payload;

    protected AuditLog() {
        // required by JPA
    }

    public AuditLog(Instant occurredAt, String sourceTopic, int sourcePartition, long sourceOffset,
                    String entityId, String action, String actor, String summary, String payload) {
        this.occurredAt = occurredAt;
        this.sourceTopic = sourceTopic;
        this.sourcePartition = sourcePartition;
        this.sourceOffset = sourceOffset;
        this.entityId = entityId;
        this.action = action;
        this.actor = actor;
        this.summary = summary;
        this.payload = payload;
    }

    public Long getId() { return id; }
    public Instant getOccurredAt() { return occurredAt; }
    public String getSourceTopic() { return sourceTopic; }
    public int getSourcePartition() { return sourcePartition; }
    public long getSourceOffset() { return sourceOffset; }
    public String getEntityId() { return entityId; }
    public String getAction() { return action; }
    public String getActor() { return actor; }
    public String getSummary() { return summary; }
    public String getPayload() { return payload; }
}