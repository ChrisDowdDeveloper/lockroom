package com.lockroom.api.accounts.internal.service;

import com.lockroom.api.accounts.internal.entity.AppUser;

import java.time.Instant;
import java.util.UUID;

public record MemberProfile(
        UUID id, String email, String username,
        String displayName, String avatarUrl, Instant createdAt, Instant updatedAt
) {
    static MemberProfile from(AppUser user) {
        return new MemberProfile(user.getId(), user.getEmail(), user.getUsername(),
                user.getDisplayName(), user.getAvatarUrl(), user.getCreatedAt(), user.getUpdatedAt());
    }
}
