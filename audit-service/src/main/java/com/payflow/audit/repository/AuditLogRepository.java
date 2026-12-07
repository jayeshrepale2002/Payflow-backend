package com.payflow.audit.repository;

import com.payflow.audit.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    boolean existsBySourceTopicAndSourcePartitionAndSourceOffset(String topic, int partition, long offset);

    List<AuditLog> findTop200ByOrderByOccurredAtDesc();

    List<AuditLog> findByEntityIdOrderByOccurredAtAsc(String entityId);
}