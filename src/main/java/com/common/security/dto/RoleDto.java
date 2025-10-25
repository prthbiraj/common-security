package com.common.security.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Set;

@Data
public class RoleDto {
    @NotBlank
    private String name;
    private Set<String> permissions;
}
