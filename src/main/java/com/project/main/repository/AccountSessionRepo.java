package com.project.main.repository;

import com.project.main.entity.AccountSession;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountSessionRepo extends JpaRepository<AccountSession, Long> {
    Optional<AccountSession> findByTokenHashAndExpiresAtAfter(String tokenHash, LocalDateTime now);
    void deleteByTokenHash(String tokenHash);
    void deleteByExpiresAtBefore(LocalDateTime now);
}
