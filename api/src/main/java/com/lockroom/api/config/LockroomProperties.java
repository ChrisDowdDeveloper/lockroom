package com.lockroom.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "lockroom")
public record LockroomProperties(
        Database database,
        Supabase supabase,
        Odds odds,
        Model model,
        Jobs jobs,
        Notifications notifications
) {

    public record Database(
            String url,
            String username,
            String password
    ) {}

    public record Supabase(
            String issuer,
            String jwksUrl
    ) {}

    public record Odds(
            String apiKey
    ) {}

    public record Model(
            String serviceUrl,
            String serviceToken
    ) {}

    public record Jobs(
            String token
    ) {}

    public record Notifications(
            String vapidPublicKey,
            String vapidPrivateKey,
            String recapWebhookUrl
    ) {}
}
