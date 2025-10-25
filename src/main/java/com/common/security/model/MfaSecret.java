package com.common.security.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="mfa_secrets")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MfaSecret {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private User user;
    private String secret;
    private boolean active = true;
    private String type;
}
