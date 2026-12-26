package com.lockroom.api.odds.internal.provider;

import com.lockroom.api.config.LockroomProperties;
import com.lockroom.api.odds.internal.provider.OddsProviderException.Kind;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class TheOddsApiProviderTest {
    // Synthetic fixture shaped like The Odds API v4 /odds response; not live data.
    private static final String ODDS = """
        [{"id":"ev1","sport_key":"americanfootball_nfl","commence_time":"2025-09-07T17:00:00Z",
          "home_team":"New Orleans Saints","away_team":"Arizona Cardinals",
          "bookmakers":[{"key":"draftkings","title":"DraftKings","last_update":"2025-09-07T12:00:00Z","markets":[
            {"key":"h2h","outcomes":[
              {"name":"Arizona Cardinals","price":-238},{"name":"New Orleans Saints","price":195}]},
            {"key":"spreads","outcomes":[
              {"name":"Arizona Cardinals","price":-110,"point":-6.5},{"name":"New Orleans Saints","price":-110,"point":6.5}]},
            {"key":"totals","outcomes":[
              {"name":"Over","price":-110,"point":42.5},{"name":"Under","price":-110,"point":42.5}]}]}]}]
        """;
    private static final Map<String, String> QUOTA =
            Map.of("x-requests-remaining", "497", "x-requests-used", "3", "x-requests-last", "3");
    private static final OddsProvider.OddsRequest FEATURED =
            OddsProvider.OddsRequest.featured(List.of("draftkings", "fanduel", "betmgm", "betrivers"));

    @Test
    void sendsExactRequestWithKeyInHeaderAndReturnsBatch() throws Exception {
        try (var f = new Fixture(ODDS, 200, QUOTA, 0)) {
            OddsProvider.OddsBatch batch = f.provider("test-key", Duration.ofSeconds(2)).fetchNflOdds(FEATURED);
            assertEquals("/v4/sports/americanfootball_nfl/odds", f.path);
            assertEquals("markets=h2h,spreads,totals&bookmakers=draftkings,fanduel,betmgm,betrivers"
                    + "&oddsFormat=american&dateFormat=iso", f.query);
            assertEquals("test-key", f.apiKey);
            assertFalse(f.query.contains("apiKey"));
            assertEquals(1, batch.events().size());
            assertEquals(3, batch.events().getFirst().bookmakers().getFirst().markets().size());
            assertEquals(0, batch.skippedMarkets());
            assertEquals(new OddsProvider.OddsQuota(497, 3, 3), batch.quota());
        }
    }

    @Test
    void missingKeyMakesNoHttpCall() throws Exception {
        try (var f = new Fixture(ODDS, 200, QUOTA, 0)) {
            var provider = f.provider("  ", Duration.ofSeconds(2));
            assertFalse(provider.enabled());
            var ex = assertThrows(OddsProviderException.class, () -> provider.fetchNflOdds(FEATURED));
            assertEquals(Kind.DISABLED, ex.kind());
            assertEquals(0, f.calls.get());
        }
    }

    @Test
    void timeoutFailsAsUnavailable() throws Exception {
        try (var f = new Fixture(ODDS, 200, QUOTA, 1500)) {
            var ex = assertThrows(OddsProviderException.class,
                    () -> f.provider("test-key", Duration.ofMillis(300)).fetchNflOdds(FEATURED));
            assertEquals(Kind.UNAVAILABLE, ex.kind());
        }
    }

    @Test
    void classifiesFailuresWithoutRetryingOrLeakingTheKey() throws Exception {
        record Case(String body, int status, Map<String, String> headers, Kind expected) {}
        for (var c : List.of(
                new Case("INVALID_KEY", 401, Map.of(), Kind.UNAUTHORIZED),
                new Case("EXCEEDED_FREQ_LIMIT", 429, Map.of(), Kind.THROTTLED),
                new Case("OUT_OF_USAGE_CREDITS", 401, Map.of("x-requests-remaining", "0"), Kind.OUT_OF_CREDITS),
                new Case("INVALID_BOOKMAKERS", 422, Map.of(), Kind.INVALID_REQUEST),
                new Case("unavailable", 503, Map.of(), Kind.UNAVAILABLE),
                new Case("{", 200, QUOTA, Kind.MALFORMED_RESPONSE),
                new Case("[{\"id\":\"ev1\"}]", 200, QUOTA, Kind.MALFORMED_RESPONSE))) {
            try (var f = new Fixture(c.body(), c.status(), c.headers(), 0)) {
                var ex = assertThrows(OddsProviderException.class,
                        () -> f.provider("test-key", Duration.ofSeconds(2)).fetchNflOdds(FEATURED));
                assertEquals(c.expected(), ex.kind(), c.body());
                assertEquals(1, f.calls.get());                     // never retries
                assertFalse(ex.getMessage().contains("test-key"));  // never leaks the key
            }
        }
    }

    private static final class Fixture implements AutoCloseable {
        final HttpServer server;
        final AtomicInteger calls = new AtomicInteger();
        volatile String path;
        volatile String query;
        volatile String apiKey;

        Fixture(String body, int status, Map<String, String> headers, long delayMs) throws Exception {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/", exchange -> {
                calls.incrementAndGet();
                path = exchange.getRequestURI().getPath();
                query = exchange.getRequestURI().getQuery();   // decoded, so commas compare cleanly
                apiKey = exchange.getRequestHeaders().getFirst("x-api-key");
                try { Thread.sleep(delayMs); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
                byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                headers.forEach((k, v) -> exchange.getResponseHeaders().set(k, v));
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(status, bytes.length);
                try (var out = exchange.getResponseBody()) { out.write(bytes); }
                finally { exchange.close(); }
            });
            server.start();
        }

        TheOddsApiProvider provider(String key, Duration readTimeout) {
            var settings = new LockroomProperties.Odds(key,
                    URI.create("http://127.0.0.1:" + server.getAddress().getPort()),
                    null, Duration.ofSeconds(2), readTimeout);
            return new TheOddsApiProvider(settings);
        }

        @Override public void close() { server.stop(0); }
    }
}
