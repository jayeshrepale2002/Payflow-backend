package com.payflow.audit.controller;

import com.payflow.audit.dto.AuditLogResponse;
import com.payflow.audit.entity.AuditLog;
import com.payflow.audit.repository.AuditLogRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/audit-logs")
public class AdminAuditController {

    private final AuditLogRepository logs;

    public AdminAuditController(AuditLogRepository logs) {
        this.logs = logs;
    }

    @GetMapping
    public List<AuditLogResponse> list(@RequestParam(required = false) String transactionId) {
        List<AuditLog> rows = (transactionId == null || transactionId.isBlank())
                ? logs.findTop200ByOrderByOccurredAtDesc()
                : logs.findByEntityIdOrderByOccurredAtAsc(transactionId.trim());
        return rows.stream().map(AuditLogResponse::from).toList();
    }
}