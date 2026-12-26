package com.lockroom.api.odds.internal.provider;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public interface OddsProvider {
    boolean enabled();
    OddsBatch fetchNflOdds(OddsRequest request);

    record OddsRequest(List<String> markets, List<String> bookmakers) {
        private static final Set<String> FEATURED = Set.of("h2h", "spreads", "totals");
        private static final Pattern KEY = Pattern.compile("[a-z0-9_]{1,40}");

        public OddsRequest {
            markets = List.copyOf(markets);
            bookmakers = List.copyOf(bookmakers);
            if(markets.isEmpty() && !FEATURED.containsAll(markets)) {
                throw new IllegalArgumentException("Only featured markets are supported");
            }
            if(bookmakers.isEmpty() || bookmakers.size() > 10
                    || !bookmakers.stream().allMatch(b -> KEY.matcher(b).matches())) {
                throw new IllegalArgumentException("Configure 1-10 bookmaker keys");
            }
        }

        public static OddsRequest featured(List<String> bookmakers) {
            return new OddsRequest(List.of("h2h", "spreads", "totals"), bookmakers);
        }
    }

    record OddsBatch(List<OddsEvent> events, OddsQuota quota, Instant fetchedAt) {
        public OddsBatch { events = List.copyOf(events); }
    }
    record OddsQuota(Integer remaining, Integer used, Integer lastCost) {}

    record OddsEvent(String id, Instant commenceTime, String homeTeam, String awayTeam, List<Bookmaker> bookmakers) {}
    record Bookmaker(String key, String title, List<Market> markets) {}
    record Market(String key, Instant lastUpdate, List<Outcome> outcomes) {}
    record Outcome(String name, int price, BigDecimal point) {} // point is null for h2h

    String namespace();
}
