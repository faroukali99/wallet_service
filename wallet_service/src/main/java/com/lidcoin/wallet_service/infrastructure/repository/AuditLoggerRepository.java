package com.lidcoin.wallet_service.infrastructure.repository;

import com.lidcoin.wallet_service.domain.model.AuditLogger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLoggerRepository extends JpaRepository<AuditLogger, Long> {

    List<AuditLogger> findByEntityId(String entityId);

    List<AuditLogger> findByAction(String action);

    List<AuditLogger> findByEventTimeBetween(LocalDateTime start, LocalDateTime end);

    List<AuditLogger> findByEntityIdOrderByEventTimeDesc(String entityId);
}