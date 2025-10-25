package com.common.security.repository;

import com.common.security.model.MfaSecret;
import com.common.security.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MfaSecretRepository extends JpaRepository<MfaSecret, Long> {
    List<MfaSecret> findByUserAndActiveTrue(User user);
}
