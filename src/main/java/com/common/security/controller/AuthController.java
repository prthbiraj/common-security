package com.common.security.controller;

import com.common.security.dto.AuthResponse;
import com.common.security.dto.LoginDto;
import com.common.security.dto.MfaVerifyDto;
import com.common.security.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDto dto, HttpServletRequest req) {
        String ip = req.getRemoteAddr();
        String ua = req.getHeader("User-Agent");
        AuthResponse resp = authService.login(dto, ip, ua);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/mfa/verify")
    public ResponseEntity<?> verifyMfa(@Valid @RequestBody MfaVerifyDto dto, HttpServletRequest req) {
        // dto contains userId, code, maybe sessionToken for the mfa attempt
        String jwt = authService.verifyMfaCode(dto.getUserId(), dto.getMfaSessionToken(), dto.getCode(), req.getRemoteAddr(), req.getHeader("User-Agent")).getToken();
        return ResponseEntity.ok(Map.of("token", jwt));
    }
}

