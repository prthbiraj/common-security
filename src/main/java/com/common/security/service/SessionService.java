package com.common.security.service;

import com.common.security.model.SessionEntity;
import com.common.security.model.User;
import com.common.security.repository.SessionRepository;
import com.common.security.repository.UserRepository;
import com.common.security.util.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class SessionService {
    private final SessionRepository repo;
    private final UserRepository userRepository;
    
    // In-memory storage for MFA sessions and temporary secrets
    private final Map<Long, MfaSession> mfaSessions = new ConcurrentHashMap<>();
    private final Map<Long, String> temporaryMfaSecrets = new ConcurrentHashMap<>();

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

    public void disableMfa(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setMfaEnabled(false);
        user.setMfaSecret(null);
        userRepository.save(user);
        clearMfaSession(userId);
        clearTemporaryMfaSecret(userId);
    }

    public void storeMfaSession(Long userId, String mfaSessionToken, String ip, String userAgent) {
        MfaSession session = new MfaSession(
                mfaSessionToken,
                ip,
                userAgent,
                Instant.now().plus(15, ChronoUnit.MINUTES) // 15 minutes expiration
        );
        mfaSessions.put(userId, session);
    }

    public boolean validateMfaSession(Long userId, String mfaSessionToken, String ip, String userAgent) {
        MfaSession session = mfaSessions.get(userId);
        if (session == null) {
            return false;
        }
        
        // Check if session is expired
        if (Instant.now().isAfter(session.expiresAt)) {
            mfaSessions.remove(userId);
            return false;
        }
        
        // Validate token, IP, and user agent
        boolean isValid = session.token.equals(mfaSessionToken) 
                && session.ipAddress.equals(ip) 
                && session.userAgent.equals(userAgent);
        
        return isValid;
    }

    public void clearMfaSession(Long userId) {
        mfaSessions.remove(userId);
    }

    public void storeTemporaryMfaSecret(Long userId, String secretKey) {
        temporaryMfaSecrets.put(userId, secretKey);
    }

    public String getTemporaryMfaSecret(Long userId) {
        return temporaryMfaSecrets.get(userId);
    }

    public void enableMfa(Long userId, String temporarySecret) {
        String storedSecret = temporaryMfaSecrets.get(userId);
        if (storedSecret == null || !storedSecret.equals(temporarySecret)) {
            throw new RuntimeException("Invalid temporary MFA secret");
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setMfaEnabled(true);
        user.setMfaSecret(temporarySecret);
        userRepository.save(user);
        
        clearTemporaryMfaSecret(userId);
    }

    public void clearTemporaryMfaSecret(Long userId) {
        temporaryMfaSecrets.remove(userId);
    }
    
    // Inner class to represent MFA session data
    private static class MfaSession {
        private final String token;
        private final String ipAddress;
        private final String userAgent;
        private final Instant expiresAt;
        
        public MfaSession(String token, String ipAddress, String userAgent, Instant expiresAt) {
            this.token = token;
            this.ipAddress = ipAddress;
            this.userAgent = userAgent;
            this.expiresAt = expiresAt;
        }
    }
}
