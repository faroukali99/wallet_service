package com.lidcoin.wallet_service.application.service;

import com.lidcoin.wallet_service.domain.model.AuditLogger;
import com.lidcoin.wallet_service.infrastructure.repository.AuditLoggerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AuditLoggerService {

    private final AuditLoggerRepository auditLoggerRepository;

    public AuditLoggerService(AuditLoggerRepository auditLoggerRepository) {
        this.auditLoggerRepository = auditLoggerRepository;
    }

    public void logEvent(String entityId, String action, String details) {
        AuditLogger auditLog = new AuditLogger(entityId, action, details);
        auditLoggerRepository.save(auditLog);
    }

    public List<AuditLogger> getLogsByEntityId(String entityId) {
        return auditLoggerRepository.findByEntityIdOrderByEventTimeDesc(entityId);
    }

    public List<AuditLogger> getLogsByAction(String action) {
        return auditLoggerRepository.findByAction(action);
    }

    public List<AuditLogger> getLogsByTimeRange(LocalDateTime start, LocalDateTime end) {
        return auditLoggerRepository.findByEventTimeBetween(start, end);
    }

    public List<AuditLogger> getAllLogs() {
        return auditLoggerRepository.findAll();
    }
}