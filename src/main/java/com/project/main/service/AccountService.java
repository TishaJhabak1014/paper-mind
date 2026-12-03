package com.project.main.service;

import com.project.main.entity.UserAccount;
import com.project.main.repository.UserAccountRepo;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class AccountService {
    private final UserAccountRepo accounts;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final RestClient restClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String googleClientId;

    public AccountService(UserAccountRepo accounts, RestClient.Builder restClientBuilder,
            @Value("${app.auth.google-client-id:}") String googleClientId) {
        this.accounts = accounts;
        this.restClient = restClientBuilder.build();
        this.googleClientId = googleClientId;
    }

    public UserAccount register(String email, String password, String displayName) {
        String normalizedEmail = normalizeEmail(email);
        validatePassword(password);
        if (accounts.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with that email already exists.");
        }
        return accounts.save(new UserAccount(normalizedEmail, cleanName(displayName), passwordEncoder.encode(password), null));
    }

    public UserAccount login(String email, String password) {
        UserAccount account = accounts.findByEmailIgnoreCase(normalizeEmail(email))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect."));
        if (password == null || password.getBytes(StandardCharsets.UTF_8).length > 72
                || account.getPasswordHash() == null || !passwordEncoder.matches(password, account.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect.");
        }
        return account;
    }

    public UserAccount googleLogin(String credential) {
        if (googleClientId == null || googleClientId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Google sign-in is not configured for this deployment.");
        }
        if (credential == null || credential.isBlank() || credential.length() > 10000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid Google credential is required.");
        }
        try {
            String body = restClient.get()
                    .uri(uriBuilder -> uriBuilder.scheme("https").host("oauth2.googleapis.com").path("/tokeninfo")
                            .queryParam("id_token", credential).build())
                    .retrieve().body(String.class);
            JsonNode claims = objectMapper.readTree(body);
            String audience = claims.path("aud").asText("");
            String issuer = claims.path("iss").asText("");
            String subject = claims.path("sub").asText("");
            String email = claims.path("email").asText("");
            boolean verified = claims.path("email_verified").asBoolean(false)
                    || "true".equalsIgnoreCase(claims.path("email_verified").asText(""));
            if (!googleClientId.equals(audience)
                    || !(issuer.equals("accounts.google.com") || issuer.equals("https://accounts.google.com"))
                    || subject.isBlank() || email.isBlank() || !verified) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Google could not verify this account.");
            }
            String normalizedEmail = normalizeEmail(email);
            String displayName = cleanName(claims.path("name").asText(""));
            UserAccount account = accounts.findByGoogleSubject(subject).orElse(null);
            if (account == null) {
                account = accounts.findByEmailIgnoreCase(normalizedEmail).orElse(null);
                if (account != null && account.getGoogleSubject() != null) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "That email is linked to another Google account.");
                }
                if (account == null) account = new UserAccount(normalizedEmail, displayName, null, subject);
                else account.setGoogleSubject(subject);
            }
            if (account.getDisplayName() == null || account.getDisplayName().isBlank()) account.setDisplayName(displayName);
            return accounts.save(account);
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Google sign-in could not be verified. Please try again.");
        }
    }

    private static String normalizeEmail(String email) {
        String normalized = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (normalized.length() > 320 || !normalized.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a valid email address.");
        }
        return normalized;
    }

    private static void validatePassword(String password) {
        if (password == null || password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must be at least 8 characters and no more than 72 bytes.");
        }
    }

    private static String cleanName(String name) {
        if (name == null) return null;
        String clean = name.trim();
        return clean.isEmpty() ? null : clean.substring(0, Math.min(clean.length(), 160));
    }
}
