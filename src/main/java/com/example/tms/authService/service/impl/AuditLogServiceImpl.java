package com.example.tms.authService.service.impl;

import com.example.tms.authService.entity.AuditLog;
import com.example.tms.authService.repository.AuditLogRepository;
import com.example.tms.authService.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Override
    @Transactional
    public void log(String actorUsername, String actorRole, String action, String module, String details) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .actorUsername(actorUsername != null ? actorUsername : "SYSTEM")
                    .actorRole(actorRole != null ? actorRole : "SYSTEM")
                    .action(action)
                    .module(module)
                    .details(details)
                    .timestamp(LocalDateTime.now())
                    .build();
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to persist audit log entry: {}", e.getMessage());
        }
    }

    @Override
    @Transactional
    public void logCurrentActor(String action, String module, String details) {
        String username = "SYSTEM";
        String role = "SYSTEM";
        try {
            org.springframework.security.core.Authentication auth = 
                    org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                username = auth.getName();
                role = auth.getAuthorities().stream()
                        .findFirst()
                        .map(org.springframework.security.core.GrantedAuthority::getAuthority)
                        .map(r -> r.replace("ROLE_", ""))
                        .orElse("USER");
            }
        } catch (Exception e) {
            log.warn("Could not extract authenticated user for audit logging: {}", e.getMessage());
        }
        log(username, role, action, module, details);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getAllAuditLogs() {
        return auditLogRepository.findAllByOrderByTimestampDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsForUser(String username) {
        return auditLogRepository.findByActorUsernameOrderByTimestampDesc(username);
    }
}
