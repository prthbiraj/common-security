
package com.common.security.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token; // JWT token if authentication is complete
    private String mfaSessionToken; // Token for MFA verification step
    private boolean mfaRequired; // Flag to indicate if MFA is needed
    private String userId; // User ID, useful for MFA verification
    private Set<String> roles; // User roles
    private Set<String> permissions; // User permissions
    // You might add more user details here if needed for the frontend
}
