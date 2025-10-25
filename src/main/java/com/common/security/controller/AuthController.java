package com.common.security.controller;

import com.common.security.dto.AuthResponse;
import com.common.security.dto.LoginDto;
import com.common.security.dto.MfaVerifyDto;
import com.common.security.dto.MfaSetupDto; // New import
import com.common.security.dto.MfaSetupResponse; // New import
import com.common.security.service.AuthService;
import jakarta.security.auth.message.AuthException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication; // New import
import org.springframework.security.core.context.SecurityContextHolder; // New import
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginDto dto, HttpServletRequest req) throws AuthException {
        String ip = req.getRemoteAddr();
        String ua = req.getHeader("User-Agent");
        AuthResponse resp = authService.login(dto, ip, ua);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/mfa/verify")
    public ResponseEntity<AuthResponse> verifyMfa(@Valid @RequestBody MfaVerifyDto dto, HttpServletRequest req) throws AuthException {
        String ip = req.getRemoteAddr();
        String ua = req.getHeader("User-Agent");
        AuthResponse resp = authService.verifyMfaCode(String.valueOf(dto.getUserId()), dto.getMfaSessionToken(), dto.getCode(), ip, ua);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/mfa/setup/initiate")
    public ResponseEntity<MfaSetupResponse> initiateMfaSetup() throws AuthException {
        // Get authenticated user's username from SecurityContext
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName(); // Assuming username is the principal name

        MfaSetupResponse response = authService.initiateMfaSetup(username);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/mfa/setup/complete")
    public ResponseEntity<Void> completeMfaSetup(@Valid @RequestBody MfaSetupDto dto) throws AuthException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        authService.completeMfaSetup(username, dto.getCode());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/mfa/disable")
    public ResponseEntity<Void> disableMfa(@Valid @RequestBody MfaSetupDto dto) throws AuthException { // Reusing MfaSetupDto for password
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        authService.disableMfa(username, dto.getPassword());
        return ResponseEntity.ok().build();
    }
}
