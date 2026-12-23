package com.eventmanagement.portal.repository;

import com.eventmanagement.portal.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {}
