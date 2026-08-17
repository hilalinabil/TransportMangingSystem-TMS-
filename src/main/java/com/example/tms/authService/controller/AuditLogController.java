package com.example.tms.authService.controller;

import com.example.tms.authService.entity.AuditLog;
import com.example.tms.authService.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<List<AuditLog>> getAuditLogs() {
        return ResponseEntity.ok(auditLogService.getAllAuditLogs());
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<List<AuditLog>> getAuditLogsForUser(@PathVariable String username) {
        return ResponseEntity.ok(auditLogService.getAuditLogsForUser(username));
    }
}
