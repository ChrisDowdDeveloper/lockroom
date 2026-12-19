package com.lockroom.api.notifications.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "notification")
@Immutable
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "kind", nullable = false, columnDefinition = "text")
    private String kind;

    @Column(name = "dedupe_key", nullable = false, columnDefinition = "text")
    private String dedupeKey;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> payload;

    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz")
    private Instant createdAt;

    protected Notification() {}

    public Notification(UUID userId,
            String kind,
            String dedupeKey,
            Map<String, Object> payload,
            Instant createdAt) {
        this.userId = userId;
        this.kind = kind;
        this.dedupeKey = dedupeKey;
        this.payload = payload;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }

    public UUID getUserId() { return userId; }

    public String getKind() { return kind; }

    public String getDedupeKey() { return dedupeKey; }

    public Map<String, Object> getPayload() { return payload; }

    public Instant getCreatedAt() { return createdAt; }

}
