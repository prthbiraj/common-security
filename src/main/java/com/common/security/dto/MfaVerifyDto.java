package com.common.security.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MfaVerifyDto {
    @NotNull
    private Long userId;
    @NotBlank private String code;
    @NotBlank private String mfaSessionToken;
}
