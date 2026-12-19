package com.lockroom.api.notifications.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "notification_delivery")
public class NotificationDelivery {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "notification_id", nullable = false)
    private UUID notificationId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "channel", nullable = false, columnDefinition = "text")
    private Channel channel;

    @Column(name = "push_subscription_id", nullable = true)
    private UUID pushSubscriptionId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "state", nullable = false, columnDefinition = "text")
    private State state;

    @Column(name = "attempt_count", nullable = false)
    private Integer attemptCount;

    @Column(name = "next_attempt_at", nullable = true, columnDefinition = "timestamptz")
    private Instant nextAttemptAt;

    @Column(name = "lease_until", nullable = true, columnDefinition = "timestamptz")
    private Instant leaseUntil;

    @Column(name = "provider_message_id", nullable = true, columnDefinition = "text")
    private String providerMessageId;

    @Column(name = "last_error", nullable = true, columnDefinition = "text")
    private String lastError;

    @Column(name = "delivered_at", nullable = true, columnDefinition = "timestamptz")
    private Instant deliveredAt;

    protected NotificationDelivery() {}

    public NotificationDelivery(UUID notificationId,
            Channel channel,
            State state,
            Integer attemptCount) {
        this.notificationId = notificationId;
        this.channel = channel;
        this.state = state;
        this.attemptCount = attemptCount;
    }

    public UUID getId() { return id; }

    public UUID getNotificationId() { return notificationId; }
    public void setNotificationId(UUID notificationId) { this.notificationId = notificationId; }

    public Channel getChannel() { return channel; }
    public void setChannel(Channel channel) { this.channel = channel; }

    public UUID getPushSubscriptionId() { return pushSubscriptionId; }
    public void setPushSubscriptionId(UUID pushSubscriptionId) { this.pushSubscriptionId = pushSubscriptionId; }

    public State getState() { return state; }
    public void setState(State state) { this.state = state; }

    public Integer getAttemptCount() { return attemptCount; }
    public void setAttemptCount(Integer attemptCount) { this.attemptCount = attemptCount; }

    public Instant getNextAttemptAt() { return nextAttemptAt; }
    public void setNextAttemptAt(Instant nextAttemptAt) { this.nextAttemptAt = nextAttemptAt; }

    public Instant getLeaseUntil() { return leaseUntil; }
    public void setLeaseUntil(Instant leaseUntil) { this.leaseUntil = leaseUntil; }

    public String getProviderMessageId() { return providerMessageId; }
    public void setProviderMessageId(String providerMessageId) { this.providerMessageId = providerMessageId; }

    public String getLastError() { return lastError; }
    public void setLastError(String lastError) { this.lastError = lastError; }

    public Instant getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(Instant deliveredAt) { this.deliveredAt = deliveredAt; }

    public enum Channel {
        IN_APP, WEB_PUSH
    }

    public enum State {
        PENDING, SENDING, SENT, FAILED, SKIPPED
    }

}
