package com.common.security.repository;


import com.common.security.model.SessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SessionRepository extends JpaRepository<SessionEntity, String> {
    List<SessionEntity> findByUserIdAndValidTrue(Long userId);
}
