package com.lockroom.api.odds.internal.provider;

import com.lockroom.api.odds.internal.repository.SportsbookCatalog;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BookCatalogTest {
    private static final SportsbookCatalog.BookCatalog CATALOG = new SportsbookCatalog.BookCatalog("the_odds_api", Map.of(
            "draftkings", new SportsbookCatalog.BookCatalog.Book(UUID.randomUUID(), "DRAFTKINGS", "DraftKings", true),
            "betrivers",  new SportsbookCatalog.BookCatalog.Book(UUID.randomUUID(), "BETRIVERS", "BetRivers", false)));

    @Test
    void keepsOnlyActiveCatalogBooksAndCountsTheRest() {
        var event = new OddsProvider.OddsEvent("ev1", Instant.parse("2025-09-07T17:00:00Z"),
                "New Orleans Saints", "Arizona Cardinals", List.of(
                new OddsProvider.Bookmaker("draftkings", "DraftKings", List.of()),
                new OddsProvider.Bookmaker("betrivers", "BetRivers", List.of()),
                new OddsProvider.Bookmaker("dk_lookalike", "DraftKings", List.of())));   // trusted-looking title, unknown key

        SportsbookCatalog.BookCatalog.FilteredOdds result = CATALOG.filter(List.of(event));

        assertEquals(List.of("DRAFTKINGS"),
                result.events().getFirst().books().stream().map(b -> b.sportsbook().code()).toList());
        assertEquals(1, result.skippedInactive());
        assertEquals(1, result.skippedUnknown());
        assertEquals(Set.of("dk_lookalike"), result.unknownKeys());
    }

    @Test void onlyActiveBooksAreRequested() {
        assertEquals(List.of("draftkings"), CATALOG.activeProviderKeys());
    }
}
