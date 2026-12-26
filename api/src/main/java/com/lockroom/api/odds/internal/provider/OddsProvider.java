package com.lockroom.api.odds.internal.provider;

import com.lockroom.api.odds.internal.provider.dto.OddsEventResponse;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Replaceable odds source. No Spring or HTTP types here, so another provider can implement it later. */
public interface OddsProvider {
    String namespace();
    boolean enabled();
    OddsBatch fetchNflOdds(OddsRequest request);

    record OddsRequest(List<String> markets, List<String> bookmakers) {
        private static final Set<String> FEATURED = Set.of("h2h", "spreads", "totals");
        private static final Pattern KEY = Pattern.compile("[a-z0-9_]{1,40}");

        public OddsRequest {
            markets = List.copyOf(markets);
            bookmakers = List.copyOf(bookmakers);
            if (markets.isEmpty() || !FEATURED.containsAll(markets))
                throw new IllegalArgumentException("Only featured markets are supported");
            if (bookmakers.isEmpty() || bookmakers.size() > 10   // more than 10 books costs an extra region
                    || !bookmakers.stream().allMatch(b -> KEY.matcher(b).matches()))
                throw new IllegalArgumentException("Configure 1–10 bookmaker keys");
        }

        public static OddsRequest featured(List<String> bookmakers) {
            return new OddsRequest(List.of("h2h", "spreads", "totals"), bookmakers);
        }
    }

    /** Validated provider events plus the quota headers and how many markets were skipped. */
    record OddsBatch(List<OddsEventResponse> events, OddsQuota quota, Instant fetchedAt, int skippedMarkets) {
        public OddsBatch { events = List.copyOf(events); }
    }

    /** From x-requests-remaining / x-requests-used / x-requests-last. Null means the header was missing. */
    record OddsQuota(Integer remaining, Integer used, Integer lastCost) {}
}
