package com.common.security.service;

import com.common.security.model.MfaSecret;
import com.common.security.model.User;
import com.common.security.repository.MfaSecretRepository;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MfaService {
    private final MfaSecretRepository mfaSecretRepo;
    private final EmailService emailService;
    private final AuditService auditService;
    private final GoogleAuthenticator gAuth = new GoogleAuthenticator();

    public String createMfaSessionForUser(User user) {
        GoogleAuthenticatorKey key = gAuth.createCredentials();
        MfaSecret sec = new MfaSecret();
        sec.setUser(user);
        sec.setSecret(key.getKey());
        sec.setType("TOTP");
        sec.setActive(true);
        mfaSecretRepo.save(sec);
        return key.getKey();
    }

    public boolean verifyCode(User user, String token, String code) {
        List<MfaSecret> secrets = mfaSecretRepo.findByUserAndActiveTrue(user);
        for (MfaSecret s : secrets) {
            if (gAuth.authorize(s.getSecret(), Integer.parseInt(code))) return true;
        }
        return false;
    }

    public void sendMfaCode(User user, String mfaSessionToken) {
        String code = RandomStringUtils.randomNumeric(6);

    }

    public boolean verifyEmailCode(User user, String codeFromUser) {
        return true;
    }

}

