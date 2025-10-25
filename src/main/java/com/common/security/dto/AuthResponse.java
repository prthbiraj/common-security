package com.common.security.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String sessionId;
    private boolean mfaRequired;
    private String mfaSessionToken;

    public static AuthResponse success(String token, String sessionId) {
        AuthResponse res = new AuthResponse();
        res.token = token;
        res.sessionId = sessionId;
        res.mfaRequired = false;
        return res;
    }

    public static AuthResponse mfaRequired(String mfaSessionToken) {
        AuthResponse res = new AuthResponse();
        res.mfaRequired = true;
        res.mfaSessionToken = mfaSessionToken;
        return res;
    }
}

