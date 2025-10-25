package com.common.security.service;

import com.common.security.dto.AuthResponse;
import com.common.security.dto.LoginDto;
import com.common.security.model.SessionEntity;
import com.common.security.model.User;
import com.common.security.repository.UserRepository;
import com.common.security.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final SessionService sessionService;
    private final MfaService mfaService;
    private final EmailService emailService;
    private final AuditService auditService;

    public AuthResponse login(LoginDto dto, String ip, String userAgent) {
        try {
            Authentication auth = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword())
            );
        } catch (AuthenticationException ex) {
            auditService.logAction("LOGIN_FAILED", null);
            throw new BadCredentialsException("Invalid username/password");
        }

        User user = userRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("user not found"));

        if (!user.isEnabled()) throw new DisabledException("User disabled");

        if (user.isMfaEnabled()) {
            // Trigger MFA flow:
            String mfaSessionToken = mfaService.createMfaSessionForUser(user);
            mfaService.sendMfaCode(user, mfaSessionToken);
            auditService.logAction("MFA_CHALLENGE_SENT", user.getId());
            return AuthResponse.mfaRequired(mfaSessionToken);
        } else {
            String jwt = jwtUtil.generateToken(user);
            SessionEntity session = sessionService.createSession(user.getId(), jwt, ip, userAgent);
            auditService.logAction("LOGIN_SUCCESS", user.getId());
            return AuthResponse.success(jwt, session.getId());
        }
    }

    public AuthResponse verifyMfaCode(Long userId, String mfaSessionToken, String code, String ip, String userAgent) {
        User user = userRepository.findById(userId).orElseThrow();
        boolean ok = mfaService.verifyCode(user, mfaSessionToken, code);
        if (!ok) {
            auditService.logAction("MFA_VERIFY_FAILED", userId);
            throw new BadCredentialsException("Invalid MFA code");
        }
        String jwt = jwtUtil.generateToken(user);
        SessionEntity session = sessionService.createSession(user.getId(), jwt, ip, userAgent);
        auditService.logAction("LOGIN_SUCCESS_MFA", userId);
        return AuthResponse.success(jwt, session.getId());
    }

    public void sendMfaCode(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        mfaService.sendMfaCode(user, null);
    }

}
