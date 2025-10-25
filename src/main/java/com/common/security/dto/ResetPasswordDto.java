package com.common.security.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResetPasswordDto {
    @NotBlank private String email;
    @NotBlank private String token; // token sent by email
    @NotBlank @Size(min=8) private String newPassword;
}
