package com.lockroom.api.football.internal.provider;

import com.lockroom.api.football.internal.provider.NflDataProvider.GameStatus;
import com.lockroom.api.football.internal.provider.NflDataProvider.Phase;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import static org.junit.jupiter.api.Assertions.*;

class EspnNflDataProviderTest {
    // Synthetic contract fixture based on community-observed ESPN field names; not live data.
    private static final String FINAL = """
        {"season":{"year":2025,"type":2},"week":{"number":1},"events":[{
          "id":"401999001","season":{"year":2025,"type":2},"competitions":[{
            "date":"2025-09-05T00:20Z",
            "dateValid":true,
            "status":{"type":{"name":"STATUS_FINAL","state":"post","completed":true}},
            "competitors":[
              {"homeAway":"away","team":{"id":"12"},"score":"21"},
              {"homeAway":"home","team":{"id":"27"},"score":"24"}
            ]
          }]
        }]}
        """;

    @Test void parsesScoreboardAndMapsSidesByHomeAwayNotOrder() throws Exception {
        try (Fixture f = new Fixture(FINAL,200,0)) {
            var week = f.provider().week(2025,Phase.REGULAR,1);
            var game = week.games().getFirst();
            assertEquals("27",game.homeId());
            assertEquals("12",game.awayId());
            assertEquals(24,game.homeScore());
            assertEquals(21,game.awayScore());
            assertEquals(GameStatus.FINAL,game.status());
            assertEquals("dates=2025&seasontype=2&week=1&limit=100",f.query);
        }
    }

    @Test void unknownStatusesWrongWeekAndMissingScoresFailClosed() throws Exception {
        for (String response : new String[]{FINAL.replace("STATUS_FINAL","STATUS_UNKNOWN"),
                FINAL.replace("\"number\":1","\"number\":2"), FINAL.replace("\"score\":\"24\"","\"x\":0"),
                FINAL.replace("\"completed\":true","\"completed\":false"), "{\"events\":[]}", "<html>oops</html>"}) {
            try (Fixture f = new Fixture(response,200,0)) {
                assertThrows(ProviderFailure.class, () -> f.provider().week(2025,Phase.REGULAR,1));
                assertEquals(1,f.calls.get());
            }
        }
    }

    @Test void transientServerFailureRetriesButRateLimitDoesNot() throws Exception {
        try (Fixture f = new Fixture(FINAL,200,1)) {
            assertEquals(1,f.provider().week(2025,Phase.REGULAR,1).games().size());
            assertEquals(2,f.calls.get());
        }
        try (Fixture f = new Fixture("rate limit",429,0)) {
            assertThrows(ProviderFailure.class, () -> f.provider().week(2025,Phase.REGULAR,1));
            assertEquals(1,f.calls.get());
        }
        try (Fixture f = new Fixture("unavailable",503,0)) {
            assertThrows(ProviderFailure.class, () -> f.provider().week(2025,Phase.REGULAR,1));
            assertEquals(3,f.calls.get());
        }
    }

    @Test void normalizesDelayedAndLiveStatusWithoutFabricatingFinalResults() throws Exception {
        String delayed=FINAL.replace("STATUS_FINAL","STATUS_POSTPONED").replace("\"post\"","\"pre\"")
                .replace("\"completed\":true","\"completed\":false");
        try (Fixture f = new Fixture(delayed,200,0)) {
            var game=f.provider().week(2025,Phase.REGULAR,1).games().getFirst();
            assertEquals(GameStatus.POSTPONED,game.status());
            assertNull(game.homeScore()); assertNull(game.awayScore());
        }
        String live=FINAL.replace("STATUS_FINAL","STATUS_HALFTIME").replace("\"post\"","\"in\"")
                .replace("\"completed\":true","\"completed\":false");
        try (Fixture f = new Fixture(live,200,0)) {
            assertEquals(GameStatus.IN_PROGRESS,f.provider().week(2025,Phase.REGULAR,1).games().getFirst().status());
        }
    }

    @Test void parsesTeamsAndUnverifiedInjurySuggestions() throws Exception {
        try (Fixture f = new Fixture("""
            {"sports":[{"leagues":[{"teams":[{"team":{"id":"12","abbreviation":"KC","displayName":"Kansas City Chiefs"}}]}]}]}
            """,200,0)) {
            assertEquals("12",f.provider().teams().getFirst().id());
        }
        try (Fixture f = new Fixture("""
            {"injuries":[{"id":"12","injuries":[{"athlete":{"id":"9001","displayName":"Fixture Player"},
               "status":"Questionable","date":"2025-09-02T12:00:00Z"}]}]}
            """,200,0)) {
            var suggestion=f.provider().injuries().getFirst();
            assertEquals("9001",suggestion.athleteId());
            assertEquals("Questionable",suggestion.status());
        }
    }

    private static final class Fixture implements AutoCloseable {
        final HttpServer server;
        final AtomicInteger calls=new AtomicInteger();
        volatile String query;
        Fixture(String body,int status,int transientFailures) throws Exception {
            server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
            server.createContext("/",exchange -> {
                query=exchange.getRequestURI().getRawQuery();
                byte[] bytes=body.getBytes(StandardCharsets.UTF_8);
                int code=calls.incrementAndGet()<=transientFailures?503:status;
                exchange.getResponseHeaders().set("Content-Type","application/json");
                exchange.sendResponseHeaders(code,bytes.length);
                try (var out=exchange.getResponseBody()) { out.write(bytes); }
                finally { exchange.close(); }
            });
            server.start();
        }
        EspnNflDataProvider provider() {
            return new EspnNflDataProvider(JsonMapper.builder().build(),
                    URI.create("http://127.0.0.1:"+server.getAddress().getPort()+"/"));
        }
        @Override public void close() { server.stop(0); }
    }
}
