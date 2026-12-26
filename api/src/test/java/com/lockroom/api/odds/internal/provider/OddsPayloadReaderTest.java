package com.lockroom.api.odds.internal.provider;

import com.lockroom.api.odds.internal.provider.OddsProviderException.Kind;
import com.lockroom.api.odds.internal.provider.dto.MarketResponse;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OddsPayloadReaderTest {
    // Synthetic fixture shaped like The Odds API v4 /odds response; not live data.
    private static final String VALID = """
        [{"id":"ev1","sport_key":"americanfootball_nfl","sport_title":"NFL",
          "commence_time":"2025-09-07T17:00:00Z",
          "home_team":"New Orleans Saints","away_team":"Arizona Cardinals",
          "bookmakers":[{"key":"draftkings","title":"DraftKings","last_update":"2025-09-07T15:00:00Z","markets":[
            {"key":"h2h","outcomes":[
              {"name":"Arizona Cardinals","price":-238},{"name":"New Orleans Saints","price":195}]},
            {"key":"spreads","last_update":"2025-09-07T15:30:00Z","outcomes":[
              {"name":"Arizona Cardinals","price":-110,"point":-3.5},{"name":"New Orleans Saints","price":-110,"point":3.5}]},
            {"key":"totals","outcomes":[
              {"name":"Over","price":-110,"point":47.5},{"name":"Under","price":-110,"point":47.5}]}]}]}]
        """;

    private final OddsPayloadReader reader = new OddsPayloadReader();

    private OddsPayloadReader.Result read(String json) {
        return reader.read(json.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void keepsExactSignedLinesNullMoneylinePointAndUtcTimes() {
        var event = read(VALID).events().getFirst();
        var book = event.bookmakers().getFirst();
        var h2h = book.markets().get(0);
        var spreads = book.markets().get(1);

        assertEquals(Instant.parse("2025-09-07T17:00:00Z"), event.commenceTime());
        assertEquals(new BigDecimal("-3.5"), spreads.outcomes().get(0).point());      // exact, scale included
        assertNull(h2h.outcomes().get(0).point());                                    // moneyline has no line
        assertEquals(Instant.parse("2025-09-07T15:00:00Z"), h2h.observedAt(book));    // falls back to the book
        assertEquals(Instant.parse("2025-09-07T15:30:00Z"), spreads.observedAt(book));// prefers the market
    }

    @Test
    void missingPriceBadTimesAndCoercionFailTheResponse() {
        List<String> badPayloads = List.of(
                VALID.replace("{\"name\":\"New Orleans Saints\",\"price\":195}", "{\"name\":\"New Orleans Saints\"}"),
                VALID.replace("\"price\":195", "\"price\":\"195\""),     // string -> int
                VALID.replace("\"price\":195", "\"price\":195.5"),       // fractional price
                VALID.replace("\"price\":195", "\"price\":50"),          // not valid American odds
                VALID.replace("\"point\":-3.5", "\"point\":\"-3.5\""),   // string -> decimal
                VALID.replace("2025-09-07T17:00:00Z", "Sunday at noon"), // invalid time
                VALID.replace("\"bookmakers\":[", "\"books\":["),        // bookmakers list missing
                "{}");                                                   // not an array
        for (String bad : badPayloads) {
            assertNotEquals(VALID, bad, "fixture replacement did not apply");
            var ex = assertThrows(OddsProviderException.class, () -> read(bad), bad);
            assertEquals(Kind.MALFORMED_RESPONSE, ex.kind(), bad);
        }
    }

    @Test
    void extraFieldsDoNotBreakValidEvents() {
        String withExtras = VALID
                .replace("\"id\":\"ev1\",", "\"id\":\"ev1\",\"links\":{\"x\":1},")
                .replace("\"title\":\"DraftKings\",", "\"title\":\"DraftKings\",\"sid\":\"dk-1\",")
                .replace("{\"key\":\"h2h\",", "{\"key\":\"h2h\",\"rank\":1,")
                .replace("\"price\":195}", "\"price\":195,\"bet_limit\":500}");
        var result = read(withExtras);
        assertEquals(3, result.events().getFirst().bookmakers().getFirst().markets().size());
        assertEquals(0, result.skippedMarkets());
    }

    @Test
    void unknownMarketsAndIncompleteGroupsAreSkippedAndCounted() {
        String json = VALID
                .replace("{\"key\":\"h2h\",", "{\"key\":\"player_pass_tds\",")    // unknown market key
                .replace("\"point\":47.5},{\"name\":\"Under\",\"price\":-110,\"point\":47.5}",
                        "\"point\":47.5},{\"name\":\"Under\",\"price\":-110,\"point\":48.5}");   // mismatched total
        var result = read(json);
        assertEquals(List.of("spreads"), result.events().getFirst().bookmakers().getFirst()
                .markets().stream().map(MarketResponse::key).toList());
        assertEquals(2, result.skippedMarkets());
    }

    @Test
    void emptyBookmakerListIsValid() {
        String json = VALID.substring(0, VALID.indexOf("\"bookmakers\":[") + "\"bookmakers\":[".length()) + "]}]";
        assertEquals(List.of(), read(json).events().getFirst().bookmakers());
    }
}
