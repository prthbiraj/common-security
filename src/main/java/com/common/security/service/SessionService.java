package com.common.security.service;

import com.common.security.model.SessionEntity;
import com.common.security.repository.SessionRepository;
import com.common.security.util.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessionService {
    private final SessionRepository repo;

    public SessionEntity createSession(Long userId, String jwt, String ip, String userAgent) {
        Claims c = JwtUtil.validateAndGetClaims(jwt);
        SessionEntity s = new SessionEntity();
        s.setId(UUID.randomUUID().toString());
        s.setUserId(userId);
        s.setCreatedAt(Instant.now());
        s.setExpiresAt(c.getExpiration().toInstant());
        s.setIpAddress(ip);
        s.setUserAgent(userAgent);
        s.setValid(true);
        return repo.save(s);
    }

    public void invalidateSession(String id) {
        repo.findById(id).ifPresent(sess -> {
            sess.setValid(false);
            repo.save(sess);
        });
    }

    public List<SessionEntity> getActiveSessions(Long userId) {
        return repo.findByUserIdAndValidTrue(userId);
    }

}
