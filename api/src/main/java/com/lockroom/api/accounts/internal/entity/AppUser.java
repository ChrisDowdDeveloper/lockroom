package com.lockroom.api.accounts.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "app_user")
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "auth_issuer", nullable = false, columnDefinition = "text")
    private String authIssuer;

    @Column(name = "auth_subject", nullable = false, columnDefinition = "text")
    private String authSubject;

    @Column(name = "email", nullable = true, columnDefinition = "text")
    private String email;

    @Column(name = "username", nullable = false, columnDefinition = "text")
    private String username;

    @Column(name = "display_name", nullable = false, columnDefinition = "text")
    private String displayName;

    @Column(name = "avatar_url", nullable = true, columnDefinition = "text")
    private String avatarUrl;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, columnDefinition = "text")
    private Status status = Status.ACTIVE;

    @Column(name = "deleted_at", nullable = true, columnDefinition = "timestamptz")
    private Instant deletedAt;

    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz")
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false, columnDefinition = "timestamptz")
    private Instant updatedAt;

    protected AppUser() {}

    public AppUser(String authIssuer,
                   String authSubject,
                   String username,
                   String displayName) {
        this.authIssuer = authIssuer;
        this.authSubject = authSubject;
        this.username = username;
        this.displayName = displayName;
    }

    @PrePersist
    private void onInsert() {
        Instant now = Instant.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    private void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getId() { return id; }

    public String getAuthIssuer() { return authIssuer; }
    public void setAuthIssuer(String authIssuer) { this.authIssuer = authIssuer; }

    public String getAuthSubject() { return authSubject; }
    public void setAuthSubject(String authSubject) { this.authSubject = authSubject; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Instant getDeletedAt() { return deletedAt; }
    public void setDeletedAt(Instant deletedAt) { this.deletedAt = deletedAt; }

    public Instant getCreatedAt() { return createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }

    public enum Status {
        ACTIVE, DELETED
    }

}
