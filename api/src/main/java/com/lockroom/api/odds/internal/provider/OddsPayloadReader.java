package com.lockroom.api.odds.internal.provider;

import com.lockroom.api.odds.internal.provider.OddsProviderException.Kind;
import com.lockroom.api.odds.internal.provider.dto.BookmakerResponse;
import com.lockroom.api.odds.internal.provider.dto.MarketResponse;
import com.lockroom.api.odds.internal.provider.dto.OddsEventResponse;
import com.lockroom.api.odds.internal.provider.dto.OutcomeResponse;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.cfg.CoercionAction;
import tools.jackson.databind.cfg.CoercionInputShape;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.type.LogicalType;

/**
 * Turns a raw /odds response into validated DTOs.
 * Contract violations fail the whole response; markets we don't use, or can't trust, are skipped and counted.
 */
final class OddsPayloadReader {
    static final String NFL = "americanfootball_nfl";
    private static final Set<String> FEATURED = Set.of("h2h", "spreads", "totals");
    private static final Pattern BOOK_KEY = Pattern.compile("[a-z0-9_]{1,40}");
    private static final BigDecimal MAX_LINE = new BigDecimal("100000000");   // numeric(12,4): 8 integer digits
    private static final TypeReference<List<OddsEventResponse>> EVENTS = new TypeReference<>() {};

    // Odds-only mapper: never coerce "195", 195.5 or "-3.5" into numbers. Spring's shared mapper is left alone.
    private static final JsonMapper STRICT = JsonMapper.builder()
            .withCoercionConfig(LogicalType.Integer, c -> c
                    .setCoercion(CoercionInputShape.String, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.EmptyString, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.Float, CoercionAction.Fail))
            .withCoercionConfig(LogicalType.Float, c -> c
                    .setCoercion(CoercionInputShape.String, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.EmptyString, CoercionAction.Fail))
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .build();

    record Result(List<OddsEventResponse> events, int skippedMarkets) {}

    Result read(byte[] body) {
        List<OddsEventResponse> raw;
        try {
            raw = STRICT.readValue(body, EVENTS);
        } catch (JacksonException ex) {
            throw malformed("Odds JSON did not match the expected shape");   // no body in the message
        }
        if (raw == null) throw malformed("Expected a JSON array of events");

        var events = new ArrayList<OddsEventResponse>();
        var eventIds = new HashSet<String>();
        int skipped = 0;
        for (OddsEventResponse e : raw) {
            if (e == null) throw malformed("Null event");
            String id = text(e.id(), "event id", 64);
            if (!eventIds.add(id)) throw malformed("Repeated event id");
            if (!NFL.equals(e.sportKey())) throw malformed("Unexpected sport");
            if (e.commenceTime() == null) throw malformed("Missing commence_time");
            String home = text(e.homeTeam(), "home_team", 120);
            String away = text(e.awayTeam(), "away_team", 120);
            if (home.equals(away)) throw malformed("Home and away are the same team");
            if (e.bookmakers() == null) throw malformed("Missing bookmakers list");   // [] is fine

            var books = new ArrayList<BookmakerResponse>();
            var bookKeys = new HashSet<String>();
            for (BookmakerResponse b : e.bookmakers()) {
                if (b == null || b.key() == null || !BOOK_KEY.matcher(b.key()).matches())
                    throw malformed("Invalid bookmaker key");
                if (!bookKeys.add(b.key())) throw malformed("Repeated bookmaker in one event");
                if (b.markets() == null) throw malformed("Missing markets list");

                var markets = new ArrayList<MarketResponse>();
                for (MarketResponse m : b.markets()) {
                    if (m == null || m.key() == null) throw malformed("Invalid market");
                    if (!FEATURED.contains(m.key())) { skipped++; continue; }   // unknown key: skip before shape checks
                    if (m.outcomes() == null) throw malformed("Missing outcomes list");
                    for (OutcomeResponse o : m.outcomes()) requireValidOutcome(o);
                    if (m.observedAt(b) == null || !completeGroup(m, home, away)) { skipped++; continue; }
                    markets.add(m);
                }
                books.add(new BookmakerResponse(b.key(), b.title(), b.lastUpdate(), List.copyOf(markets)));
            }
            events.add(new OddsEventResponse(id, e.sportKey(), e.sportTitle(), e.commenceTime(),
                    home, away, List.copyOf(books)));
        }
        return new Result(List.copyOf(events), skipped);
    }

    private static void requireValidOutcome(OutcomeResponse o) {
        if (o == null) throw malformed("Null outcome");
        text(o.name(), "outcome name", 120);
        if (o.price() == null) throw malformed("Missing price");
        if (o.price() > -100 && o.price() < 100) throw malformed("Invalid American price");
        if (o.point() != null && (o.point().scale() > 4 || o.point().abs().compareTo(MAX_LINE) >= 0))
            throw malformed("Line does not fit numeric(12,4)");
    }

    /** Both sides present and consistent: h2h home/away no line, spreads opposite lines, totals Over/Under same line. */
    private static boolean completeGroup(MarketResponse m, String home, String away) {
        if (m.outcomes().size() != 2) return false;
        OutcomeResponse a = m.outcomes().get(0);
        OutcomeResponse b = m.outcomes().get(1);
        return switch (m.key()) {
            case "h2h" -> pair(a, b, home, away) && a.point() == null && b.point() == null;
            case "spreads" -> pair(a, b, home, away) && a.point() != null && b.point() != null
                    && a.point().compareTo(b.point().negate()) == 0;
            case "totals" -> pair(a, b, "Over", "Under") && a.point() != null && b.point() != null
                    && a.point().compareTo(b.point()) == 0 && a.point().signum() > 0;
            default -> false;
        };
    }

    private static boolean pair(OutcomeResponse a, OutcomeResponse b, String x, String y) {
        String first = a.name().strip();
        String second = b.name().strip();
        return (first.equals(x) && second.equals(y)) || (first.equals(y) && second.equals(x));
    }

    private static String text(String value, String field, int max) {
        if (value == null) throw malformed("Missing " + field);
        String s = value.strip();
        if (s.isEmpty() || s.length() > max || s.codePoints().anyMatch(Character::isISOControl))
            throw malformed("Invalid " + field);
        return s;
    }

    private static OddsProviderException malformed(String message) {
        return new OddsProviderException(Kind.MALFORMED_RESPONSE, message, 200, null, null);
    }
}
