package com.lockroom.api.odds.internal.provider;

import com.lockroom.api.odds.internal.catalog.BookCatalog;
import com.lockroom.api.odds.internal.catalog.BookCatalog.Book;
import com.lockroom.api.odds.internal.catalog.BookCatalog.FilteredOdds;
import com.lockroom.api.odds.internal.provider.dto.BookmakerResponse;
import com.lockroom.api.odds.internal.provider.dto.OddsEventResponse;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BookCatalogTest {
    private static final BookCatalog CATALOG = new BookCatalog("the_odds_api", Map.of(
            "draftkings", new Book(UUID.randomUUID(), "DRAFTKINGS", "DraftKings", true),
            "betrivers", new Book(UUID.randomUUID(), "BETRIVERS", "BetRivers", false)));

    @Test
    void keepsOnlyActiveCatalogBooksAndCountsTheRest() {
        var event = new OddsEventResponse("ev1", "americanfootball_nfl", "NFL",
                Instant.parse("2025-09-07T17:00:00Z"), "New Orleans Saints", "Arizona Cardinals", List.of(
                new BookmakerResponse("draftkings", "DraftKings", null, List.of()),
                new BookmakerResponse("betrivers", "BetRivers", null, List.of()),
                new BookmakerResponse("dk_lookalike", "DraftKings", null, List.of())));   // trusted-looking title, unknown key

        FilteredOdds result = CATALOG.filter(List.of(event));

        assertEquals(List.of("DRAFTKINGS"),
                result.events().getFirst().books().stream().map(b -> b.sportsbook().code()).toList());
        assertEquals(1, result.skippedInactive());
        assertEquals(1, result.skippedUnknown());
        assertEquals(Set.of("dk_lookalike"), result.unknownKeys());
    }

    @Test
    void onlyActiveBooksAreRequested() {
        assertEquals(List.of("draftkings"), CATALOG.activeProviderKeys());
    }
}
