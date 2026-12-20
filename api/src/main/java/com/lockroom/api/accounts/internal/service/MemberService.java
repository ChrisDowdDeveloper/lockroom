package com.lockroom.api.accounts.internal.service;

import com.lockroom.api.accounts.AccountDirectory;
import com.lockroom.api.accounts.internal.entity.AppUser;
import com.lockroom.api.accounts.internal.repository.AppUserRepository;
import java.net.URI;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MemberService implements AccountDirectory {
    private static final Pattern CUSTOM_USERNAME = Pattern.compile("[a-z0-9_]{3,24}");
    private final AppUserRepository users;

    public MemberService(AppUserRepository users) { this.users = users; }

    @Transactional
    public MemberProfile synchronize(VerifiedIdentity identity) {
        // Generated handles are outside the editable namespace (3–24 characters).
        String temporaryUsername = "member_" + UUID.randomUUID().toString().replace("-", "");
        users.insertIfAbsent(identity.issuer(), identity.subject(), identity.email(), temporaryUsername);
        AppUser user = locked(identity);
        if (!Objects.equals(user.getEmail(), identity.email())) {
            user.setEmail(identity.email());
            users.saveAndFlush(user);
        }
        return MemberProfile.from(user);
    }

    @Transactional(readOnly = true)
    public MemberProfile me(VerifiedIdentity identity) {
        return MemberProfile.from(active(users.findByAuthIssuerAndAuthSubject(
                identity.issuer(), identity.subject()).orElseThrow(MemberService::notRegistered)));
    }

    @Transactional
    public MemberProfile update(VerifiedIdentity identity, ProfileUpdate request) {
        AppUser user = locked(identity);
        if (request == null) throw badProfile("Missing profile");
        String username = request.username() == null ? "" : request.username().strip().toLowerCase(Locale.ROOT);
        // Allow keeping the server-generated temporary handle unchanged.
        if (!username.equals(user.getUsername()) && !CUSTOM_USERNAME.matcher(username).matches()) {
            throw badProfile("Username must be 3–24 ASCII letters, digits or underscores");
        }
        String displayName = request.displayName() == null ? "" : request.displayName().strip();
        if (displayName.isBlank() || displayName.codePointCount(0, displayName.length()) > 80 ||
                displayName.codePoints().anyMatch(Character::isISOControl)) {
            throw badProfile("Display name must be 1–80 characters");
        }
        String avatar = normalizeAvatar(request.avatarUrl());
        user.setUsername(username);
        user.setDisplayName(displayName);
        user.setAvatarUrl(avatar);
        try {
            users.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            // Only username is a unique field being changed here; PostgreSQL is race-safe.
            for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
                if (cause instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Username unavailable");
                }
            }
            throw ex;
        }
        return MemberProfile.from(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UUID resolveActiveUser(String verifiedIssuer, String verifiedSubject) {
        return active(users.findByAuthIssuerAndAuthSubject(verifiedIssuer, verifiedSubject)
                .orElseThrow(MemberService::notRegistered)).getId();
    }

    @Override
    @Transactional(readOnly = true)
    public UUID requireActiveUser(UUID userId) {
        return active(users.findById(userId).orElseThrow(MemberService::notRegistered)).getId();
    }

    private AppUser locked(VerifiedIdentity identity) {
        return active(users.findForUpdate(identity.issuer(), identity.subject())
                .orElseThrow(MemberService::notRegistered));
    }

    private static AppUser active(AppUser user) {
        if (user.getStatus() != AppUser.Status.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account inactive");
        }
        return user;
    }

    private static ResponseStatusException notRegistered() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "Account registration required");
    }

    private static ResponseStatusException badProfile(String reason) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, reason);
    }

    private static String normalizeAvatar(String value) {
        if (value == null || value.isBlank()) return null;
        String url = value.strip();
        if (url.length() > 2048) throw badProfile("Invalid avatar URL");
        try {
            URI uri = URI.create(url);
            if (!"https".equalsIgnoreCase(uri.getScheme()) ||
                    uri.getHost() == null || uri.getRawUserInfo() != null) {
                throw new IllegalArgumentException("Invalid URL");
            }
            return url;
        } catch (IllegalArgumentException ex) {
            throw badProfile("Avatar URL must be HTTPS");
        }
    }
}
