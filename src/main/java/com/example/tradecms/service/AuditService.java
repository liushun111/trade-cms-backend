package com.example.tradecms.service;

import com.example.tradecms.domain.AuditLog;
import com.example.tradecms.repo.AuditLogRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final AuditLogRepository logs;

    public AuditService(AuditLogRepository logs) {
        this.logs = logs;
    }

    public void record(String action, String resourceType, Long resourceId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        AuditLog log = new AuditLog();
        log.username = auth == null ? "anonymous" : auth.getName();
        log.action = action;
        log.resourceType = resourceType;
        log.resourceId = resourceId;
        logs.save(log);
    }
}
