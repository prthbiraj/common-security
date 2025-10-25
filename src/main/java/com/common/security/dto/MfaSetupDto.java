
package com.common.security.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MfaSetupDto {
    @NotBlank
    private String password; // To confirm user identity before enabling MFA
    @NotBlank
    private String code; // The initial MFA code to verify setup
}
