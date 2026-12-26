package com.lockroom.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;
import java.time.Duration;
import java.util.List;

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
            String apiKey,
            URI baseUrl,
            List<String> bookmakers,
            Duration connectTimeout,
            Duration readTimeout
    ) {
        public Odds {
            baseUrl = baseUrl != null ? baseUrl : URI.create("https://api.the-odds-api.com");
            bookmakers = bookmakers != null && !bookmakers.isEmpty()
                    ? List.copyOf(bookmakers)
                    : List.of("draftkings", "fanduel", "betmgm", "betrivers");
            connectTimeout = connectTimeout != null ? connectTimeout : Duration.ofSeconds(5);
            readTimeout = readTimeout != null ? readTimeout : Duration.ofSeconds(10);
        }

        public boolean enabled() { return apiKey != null && !apiKey.isBlank(); }

        @Override public String toString() {
            return  "Odds[enabled=" + enabled() + ", baseUrl=" + baseUrl + ", bookmakers=" + bookmakers + "]";
        }
    }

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
