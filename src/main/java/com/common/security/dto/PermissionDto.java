package com.common.security.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PermissionDto {
    @NotBlank
    private String name;
    private String description;
}
