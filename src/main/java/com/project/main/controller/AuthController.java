package com.project.main.controller;

import com.project.main.entity.UserAccount;
import com.project.main.repository.UserAccountRepo;
import com.project.main.service.AccountService;
import com.project.main.service.SessionTokenService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final String SESSION_COOKIE = "papermind_session";
    private final AccountService accountService;
    private final SessionTokenService sessionTokens;
    private final UserAccountRepo accounts;

    public AuthController(AccountService accountService, SessionTokenService sessionTokens, UserAccountRepo accounts) {
        this.accountService = accountService;
        this.sessionTokens = sessionTokens;
        this.accounts = accounts;
    }

    @PostMapping("/register")
    public AccountView register(@RequestBody EmailAuthRequest request, HttpServletRequest servletRequest, HttpServletResponse response) {
        return signIn(accountService.register(request.email(), request.password(), request.displayName()), servletRequest, response);
    }

    @PostMapping("/login")
    public AccountView login(@RequestBody EmailAuthRequest request, HttpServletRequest servletRequest, HttpServletResponse response) {
        return signIn(accountService.login(request.email(), request.password()), servletRequest, response);
    }

    @PostMapping("/google")
    public AccountView google(@RequestBody GoogleAuthRequest request, HttpServletRequest servletRequest, HttpServletResponse response) {
        return signIn(accountService.googleLogin(request.credential()), servletRequest, response);
    }

    @GetMapping("/me")
    public AccountView me(HttpServletRequest request) {
        Long id = sessionAccountId(request);
        if (id == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sign in to access your account.");
        return view(accounts.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED)));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        if (request.getCookies() != null) {
            Arrays.stream(request.getCookies()).filter(cookie -> SESSION_COOKIE.equals(cookie.getName()))
                    .forEach(cookie -> sessionTokens.revoke(cookie.getValue()));
        }
        response.addHeader(HttpHeaders.SET_COOKIE, sessionCookie("", request, 0).toString());
        return ResponseEntity.noContent().build();
    }

    public Long sessionAccountId(HttpServletRequest request) {
        if (request.getCookies() == null) return null;
        return Arrays.stream(request.getCookies())
                .filter(cookie -> SESSION_COOKIE.equals(cookie.getName()))
                .map(Cookie::getValue)
                .map(sessionTokens::accountId)
                .filter(id -> id != null)
                .findFirst().orElse(null);
    }

    private AccountView signIn(UserAccount account, HttpServletRequest request, HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, sessionCookie(sessionTokens.issue(account), request,
                SessionTokenService.SESSION_SECONDS).toString());
        return view(account);
    }

    private static ResponseCookie sessionCookie(String token, HttpServletRequest request, long maxAge) {
        boolean secure = request.isSecure() || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"));
        return ResponseCookie.from(SESSION_COOKIE, token)
                .httpOnly(true).secure(secure).path("/").sameSite(secure ? "None" : "Lax").maxAge(maxAge).build();
    }

    private static AccountView view(UserAccount account) {
        return new AccountView(account.getId(), account.getEmail(), account.getDisplayName());
    }

    public record EmailAuthRequest(String email, String password, String displayName) {}
    public record GoogleAuthRequest(String credential) {}
    public record AccountView(Long id, String email, String displayName) {}
}
