package com.bank.creditscoring.service;

import com.bank.creditscoring.model.AuditLog;
import com.bank.creditscoring.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AuditLog logAccess(String operationType, String entityType, String entityId,
                              String userId, String ipAddress, String requestData,
                              String responseData, String status) {
        AuditLog auditLog = new AuditLog();
        auditLog.setOperationType(operationType);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setUserId(userId);
        auditLog.setIpAddress(ipAddress);
        auditLog.setRequestData(requestData);
        auditLog.setResponseData(responseData);
        auditLog.setStatus(status);

        AuditLog saved = auditLogRepository.save(auditLog);

        log.info("Audit log created: operation={}, entity={}, entityId={}, user={}, status={}",
                operationType, entityType, entityId, userId, status);

        return saved;
    }

    public AuditLog logRead(String entityType, String entityId, String userId, String ipAddress) {
        return logAccess("READ", entityType, entityId, userId, ipAddress, null, null, "SUCCESS");
    }

    public AuditLog logCreate(String entityType, String entityId, String userId,
                              String ipAddress, String requestData) {
        return logAccess("CREATE", entityType, entityId, userId, ipAddress, requestData, null, "SUCCESS");
    }

    public AuditLog logUpdate(String entityType, String entityId, String userId,
                              String ipAddress, String requestData) {
        return logAccess("UPDATE", entityType, entityId, userId, ipAddress, requestData, null, "SUCCESS");
    }

    public AuditLog logDelete(String entityType, String entityId, String userId, String ipAddress) {
        return logAccess("DELETE", entityType, entityId, userId, ipAddress, null, null, "SUCCESS");
    }

    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAll();
    }

    public List<AuditLog> getLogsByOperationType(String operationType) {
        return auditLogRepository.findByOperationType(operationType);
    }

    public List<AuditLog> getLogsByEntityType(String entityType) {
        return auditLogRepository.findByEntityType(entityType);
    }

    public List<AuditLog> getLogsByUserId(String userId) {
        return auditLogRepository.findByUserId(userId);
    }

    public List<AuditLog> getLogsByDateRange(LocalDateTime from, LocalDateTime to) {
        return auditLogRepository.findByTimestampBetween(from, to);
    }

    public List<AuditLog> getLogsByEntityTypeAndOperationType(String entityType, String operationType) {
        return auditLogRepository.findByEntityTypeAndOperationType(entityType, operationType);
    }
}
