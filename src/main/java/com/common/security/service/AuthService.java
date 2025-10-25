
package com.common.security.service;

import com.common.security.dto.AuthResponse;
import com.common.security.dto.LoginDto;
import com.common.security.dto.MfaSetupResponse;
import com.common.security.model.Role;
import com.common.security.model.User;
import com.common.security.repository.UserRepository; // Missing import
import com.common.security.util.JwtUtil;
import com.common.security.util.MfaUtil;
import jakarta.security.auth.message.AuthException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final MfaUtil mfaUtil;
    private final PasswordEncoder passwordEncoder;
    private final SessionService sessionService; // Missing import
    private final AuditService auditService; // Missing import
    private final EmailService emailService; // Missing import
    private final MfaService mfaService; // Missing import

    public AuthResponse login(LoginDto dto, String ip, String userAgent) throws AuthException {
        // 1. Authenticate username/password
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new AuthException("User not found after authentication."));

        // 2. Check for MFA
        if (user.isMfaEnabled()) {
            String mfaSessionToken = UUID.randomUUID().toString();
            sessionService.storeMfaSession(user.getId(), mfaSessionToken, ip, userAgent);

            return AuthResponse.builder()
                    .mfaRequired(true)
                    .mfaSessionToken(mfaSessionToken)
                    .userId(user.getId().toString())
                    .build();
        }

        // 3. If no MFA, generate JWT with roles and permissions
        return generateAuthResponseWithToken(user);
    }

    public AuthResponse verifyMfaCode(String userId, String mfaSessionToken, String code, String ip, String userAgent) throws AuthException {
        // 1. Retrieve user and validate MFA session token
        User user = userRepository.findById(Long.parseLong(userId))
                .orElseThrow(() -> new AuthException("User not found."));

        // 2. Validate mfaSessionToken against stored session
        if (!sessionService.validateMfaSession(user.getId(), mfaSessionToken, ip, userAgent)) {
            throw new AuthException("Invalid or expired MFA session.");
        }

        // 3. Verify MFA code
        if (!mfaService.verifyCode(user, mfaSessionToken, code)) {
            throw new AuthException("Invalid MFA code.");
        }

        // 4. Clear MFA session and generate JWT
        sessionService.clearMfaSession(user.getId());
        return generateAuthResponseWithToken(user);
    }

    public MfaSetupResponse initiateMfaSetup(String username) throws AuthException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AuthException("User not found."));

        if (user.isMfaEnabled()) {
            throw new AuthException("MFA is already enabled for this user.");
        }

        String secretKey = mfaService.createMfaSessionForUser(user);
        sessionService.storeTemporaryMfaSecret(user.getId(), secretKey);

        String qrCodeImageUrl = mfaUtil.generateQrCodeImageUri(secretKey, username, "YourAppName");
        return MfaSetupResponse.builder()
                .secretKey(secretKey)
                .qrCodeImageUrl(qrCodeImageUrl)
                .build();
    }

    public void completeMfaSetup(String username, String code) throws AuthException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AuthException("User not found."));

        String temporarySecret = sessionService.getTemporaryMfaSecret(user.getId());
        if (temporarySecret == null || temporarySecret.isEmpty()) {
            throw new AuthException("MFA setup not initiated or expired.");
        }

        if (!mfaService.verifyCode(user, "", code)) {
            throw new AuthException("Invalid MFA code. Setup failed.");
        }

        sessionService.enableMfa(user.getId(), temporarySecret);
        sessionService.clearTemporaryMfaSecret(user.getId());
    }

    public void disableMfa(String username, String password) throws AuthException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AuthException("User not found."));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new AuthException("Incorrect password.");
        }

        sessionService.disableMfa(user.getId());
    }

    private AuthResponse generateAuthResponseWithToken(User user) {
        Set<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        Set<String> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(permission -> permission.getName())
                .collect(Collectors.toSet());

        String jwt = jwtUtil.generateToken(user);

        return AuthResponse.builder()
                .token(jwt)
                .mfaRequired(false)
                .userId(user.getId().toString())
                .roles(roles)
                .permissions(permissions)
                .build();
    }
}
