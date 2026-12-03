package com.project.main.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_account", uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_account_email", columnNames = "email"),
        @UniqueConstraint(name = "uk_user_account_google_subject", columnNames = "google_subject")
})
public class UserAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 320)
    private String email;

    @Column(name = "display_name", length = 160)
    private String displayName;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "google_subject")
    private String googleSubject;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected UserAccount() {}

    public UserAccount(String email, String displayName, String passwordHash, String googleSubject) {
        this.email = email;
        this.displayName = displayName;
        this.passwordHash = passwordHash;
        this.googleSubject = googleSubject;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getDisplayName() { return displayName; }
    public String getPasswordHash() { return passwordHash; }
    public String getGoogleSubject() { return googleSubject; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public void setGoogleSubject(String googleSubject) { this.googleSubject = googleSubject; }
}
