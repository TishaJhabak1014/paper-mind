package com.project.main.service;

import com.project.main.entity.UserAccount;
import com.project.main.entity.AccountSession;
import com.project.main.repository.AccountSessionRepo;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SessionTokenService {
    public static final long SESSION_SECONDS = 7L * 24 * 60 * 60;
    private static final SecureRandom RANDOM = new SecureRandom();
    private final AccountSessionRepo sessions;

    public SessionTokenService(AccountSessionRepo sessions) {
        this.sessions = sessions;
    }

    @Transactional
    public String issue(UserAccount account) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        LocalDateTime now = LocalDateTime.now();
        sessions.deleteByExpiresAtBefore(now);
        sessions.save(new AccountSession(account, hash(token), now.plusSeconds(SESSION_SECONDS)));
        return token;
    }

    @Transactional(readOnly = true)
    public Long accountId(String token) {
        if (token == null || token.length() != 43) return null;
        return sessions.findByTokenHashAndExpiresAtAfter(hash(token), LocalDateTime.now())
                .map(AccountSession::getAccountId).orElse(null);
    }

    @Transactional
    public void revoke(String token) {
        if (token != null && token.length() == 43) sessions.deleteByTokenHash(hash(token));
    }

    private static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.US_ASCII)));
        } catch (Exception exception) {
            throw new IllegalStateException("SHA-256 is not available.", exception);
        }
    }
}
