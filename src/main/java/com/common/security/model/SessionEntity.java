package com.common.security.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name="sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionEntity {
    @Id
    private String id;
    private Long userId;
    private Instant createdAt;
    private Instant expiresAt;
    private String ipAddress;
    private String userAgent;
    private boolean valid = true;
}

