package com.common.security.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Slf4j
@Service
public class AuditService {

    public void logAction(String action, Long userId) {
        String logEntry = String.format("[%s] User ID: %d | Action: %s",
                LocalDateTime.now(), userId, action);

        // Option 1: Just log to console (H2 demo)
        log.info(logEntry);

        // Option 2: Persist to DB in a real setup (AuditLog entity + repository)
        // auditLogRepository.save(new AuditLog(userId, action, LocalDateTime.now()));
    }
}

