package com.lockroom.api.accounts.internal.service;

import org.springframework.security.oauth2.jwt.Jwt;

public record VerifiedIdentity(String issuer,  String subject, String email) {
    public static VerifiedIdentity from (Jwt jwt) {
        Object rawEmail = jwt.getClaims().get("email");
        String email = rawEmail instanceof String s && !s.isBlank() && s.length() <= 320 ? s : null;
        return new VerifiedIdentity(jwt.getIssuer().toString(), jwt.getSubject(), email);
    }
}
