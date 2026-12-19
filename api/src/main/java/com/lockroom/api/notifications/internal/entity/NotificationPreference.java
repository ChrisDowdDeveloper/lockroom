package com.lockroom.api.notifications.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "notification_preference")
public class NotificationPreference {
    @Id
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "reminder_enabled", nullable = false)
    private Boolean reminderEnabled = false;

    @Column(name = "reminder_minutes", nullable = false)
    private Integer reminderMinutes = 60;

    @Column(name = "extra_reminder_minutes", nullable = true)
    private Integer extraReminderMinutes;

    @Column(name = "challenge_enabled", nullable = false)
    private Boolean challengeEnabled = false;

    @Column(name = "weekly_award_enabled", nullable = false)
    private Boolean weeklyAwardEnabled = false;

    @Column(name = "in_app_enabled", nullable = false)
    private Boolean inAppEnabled = true;

    @Column(name = "web_push_enabled", nullable = false)
    private Boolean webPushEnabled = false;

    protected NotificationPreference() {}

    public NotificationPreference(UUID userId) {
        this.userId = userId;
    }

    public UUID getUserId() { return userId; }

    public Boolean getReminderEnabled() { return reminderEnabled; }
    public void setReminderEnabled(Boolean reminderEnabled) { this.reminderEnabled = reminderEnabled; }

    public Integer getReminderMinutes() { return reminderMinutes; }
    public void setReminderMinutes(Integer reminderMinutes) { this.reminderMinutes = reminderMinutes; }

    public Integer getExtraReminderMinutes() { return extraReminderMinutes; }
    public void setExtraReminderMinutes(Integer extraReminderMinutes) { this.extraReminderMinutes = extraReminderMinutes; }

    public Boolean getChallengeEnabled() { return challengeEnabled; }
    public void setChallengeEnabled(Boolean challengeEnabled) { this.challengeEnabled = challengeEnabled; }

    public Boolean getWeeklyAwardEnabled() { return weeklyAwardEnabled; }
    public void setWeeklyAwardEnabled(Boolean weeklyAwardEnabled) { this.weeklyAwardEnabled = weeklyAwardEnabled; }

    public Boolean getInAppEnabled() { return inAppEnabled; }
    public void setInAppEnabled(Boolean inAppEnabled) { this.inAppEnabled = inAppEnabled; }

    public Boolean getWebPushEnabled() { return webPushEnabled; }
    public void setWebPushEnabled(Boolean webPushEnabled) { this.webPushEnabled = webPushEnabled; }

}
