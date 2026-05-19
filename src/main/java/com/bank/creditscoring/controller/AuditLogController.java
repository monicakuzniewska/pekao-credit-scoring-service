package com.bank.creditscoring.controller;

import com.bank.creditscoring.model.AuditLog;
import com.bank.creditscoring.service.AuditLogService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public ResponseEntity<List<AuditLog>> getAuditLogs(
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {

        if (from != null && to != null) {
            return ResponseEntity.ok(auditLogService.getLogsByDateRange(from, to));
        }
        if (entityType != null && operationType != null) {
            return ResponseEntity.ok(auditLogService.getLogsByEntityTypeAndOperationType(entityType, operationType));
        }
        if (operationType != null) {
            return ResponseEntity.ok(auditLogService.getLogsByOperationType(operationType));
        }
        if (entityType != null) {
            return ResponseEntity.ok(auditLogService.getLogsByEntityType(entityType));
        }
        if (userId != null) {
            return ResponseEntity.ok(auditLogService.getLogsByUserId(userId));
        }

        return ResponseEntity.ok(auditLogService.getAllLogs());
    }
}
