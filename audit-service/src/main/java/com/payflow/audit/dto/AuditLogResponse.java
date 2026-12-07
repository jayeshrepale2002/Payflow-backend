package com.payflow.audit.dto;

import com.payflow.audit.entity.AuditLog;

import java.time.Instant;

public record AuditLogResponse(
        Long id,
        Instant occurredAt,
        String action,
        String actor,
        String summary,
        String entityId) {

    public static AuditLogResponse from(AuditLog log) {
        return new AuditLogResponse(log.getId(), log.getOccurredAt(), log.getAction(),
                log.getActor(), log.getSummary(), log.getEntityId());
    }
}