package com.lockroom.api.groups.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "group_season_member")
@IdClass(GroupSeasonMemberId.class)
public class GroupSeasonMember {
    @Id
    @Column(name = "group_season_id", nullable = false, updatable = false)
    private UUID groupSeasonId;

    @Column(name = "group_id", nullable = false)
    private UUID groupId;

    @Id
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "enrolled_at", nullable = false, columnDefinition = "timestamptz")
    private Instant enrolledAt;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, columnDefinition = "text")
    private Status status;

    @Column(name = "status_changed_at", nullable = false, columnDefinition = "timestamptz")
    private Instant statusChangedAt;

    protected GroupSeasonMember() {}

    public GroupSeasonMember(UUID groupSeasonId,
            UUID groupId,
            UUID userId,
            Instant enrolledAt,
            Status status,
            Instant statusChangedAt) {
        this.groupSeasonId = groupSeasonId;
        this.groupId = groupId;
        this.userId = userId;
        this.enrolledAt = enrolledAt;
        this.status = status;
        this.statusChangedAt = statusChangedAt;
    }

    public UUID getGroupSeasonId() { return groupSeasonId; }

    public UUID getGroupId() { return groupId; }
    public void setGroupId(UUID groupId) { this.groupId = groupId; }

    public UUID getUserId() { return userId; }

    public Instant getEnrolledAt() { return enrolledAt; }
    public void setEnrolledAt(Instant enrolledAt) { this.enrolledAt = enrolledAt; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Instant getStatusChangedAt() { return statusChangedAt; }
    public void setStatusChangedAt(Instant statusChangedAt) { this.statusChangedAt = statusChangedAt; }

    public enum Status {
        ACTIVE, INACTIVE
    }

}
