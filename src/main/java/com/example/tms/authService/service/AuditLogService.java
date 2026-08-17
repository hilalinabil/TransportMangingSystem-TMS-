package com.example.tms.authService.service;

import com.example.tms.authService.entity.AuditLog;

import java.util.List;

public interface AuditLogService {
    void log(String actorUsername, String actorRole, String action, String module, String details);
    void logCurrentActor(String action, String module, String details);
    List<AuditLog> getAllAuditLogs();
    List<AuditLog> getAuditLogsForUser(String username);
}
