package com.common.security.aop;

import com.common.security.model.AuditAction;
import com.common.security.model.AuditLog;
import com.common.security.repository.AuditLogRepository;
import com.common.security.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {
    private final AuditLogRepository auditRepo;

    @AfterReturning("@annotation(com.example.audit.AuditAction) && @annotation(a)")
    public void afterAction(JoinPoint jp, AuditAction a) {
        // Extract user id from security context if present
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long userId = null;
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails details) {
            userId = details.getId();
        }
        AuditLog log = new AuditLog();
        log.setUserId(userId);
        log.setAction(a.name());
        log.setDetails(jp.getSignature().toShortString());
        log.setCreatedAt(Instant.now());
        auditRepo.save(log);
    }
}

