package com.bank.creditscoring.repository;

import com.bank.creditscoring.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByOperationType(String operationType);

    List<AuditLog> findByEntityType(String entityType);

    List<AuditLog> findByUserId(String userId);

    List<AuditLog> findByTimestampBetween(LocalDateTime from, LocalDateTime to);

    List<AuditLog> findByEntityTypeAndOperationType(String entityType, String operationType);

    List<AuditLog> findByEntityTypeAndEntityId(String entityType, String entityId);
}
