package com.lockroom.api.config;

import java.util.UUID;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidators;

/** Validate signed Supabase user access tokens, not API keys or anonymous sessions. */
public final class SupabaseJwtValidators {
    private SupabaseJwtValidators() {}

    public static OAuth2TokenValidator<Jwt> forIssuer(String issuer) {
        return new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(issuer),
                SupabaseJwtValidators::validateUserClaims
        );
    }

    private static OAuth2TokenValidatorResult validateUserClaims(Jwt jwt) {
        if (jwt.getExpiresAt() == null || jwt.getIssuedAt() == null ||
                jwt.getAudience() == null || !jwt.getAudience().contains("authenticated") ||
                !"authenticated".equals(jwt.getClaims().get("role")) ||
                !Boolean.FALSE.equals(jwt.getClaims().get("is_anonymous")) ||
                !canonicalUuid(jwt.getSubject())) {
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_token", "Invalid user access token", null));
        }
        return OAuth2TokenValidatorResult.success();
    }

    private static boolean canonicalUuid(String value) {
        if (value == null) return false;
        try {
            return UUID.fromString(value).toString().equals(value);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
