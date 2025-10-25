package com.common.security.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Set;

@Data
public class UserDto {
    @NotBlank
    private String username;
    @NotBlank private String email;
    @Size(min=8) private String password; // when creating
    private Set<String> roles;
}

