package com.lockroom.api.odds.internal.catalog;

import com.lockroom.api.odds.internal.provider.dto.BookmakerResponse;
import com.lockroom.api.odds.internal.provider.dto.OddsEventResponse;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

public record BookCatalog(String namespace, Map<String, BookCatalog.Book> byProviderKey) {
    public record Book(UUID id, String code, String name, boolean active) {}

    public record ApprovedBook(Book sportsbook, BookmakerResponse quotes) {}

    public record ApprovedEvent(String providerEventId, Instant commenceTime,
                                String homeTeam, String awayTeam, List<ApprovedBook> books) {}

    public record FilteredOdds(List<ApprovedEvent> events, int skippedUnknown, int skippedInactive, Set<String> unknownKeys) {}

    public BookCatalog {
        byProviderKey = Map.copyOf(byProviderKey);
    }

    public List<String> activeProviderKeys() {
        return byProviderKey.entrySet().stream()
                .filter(e -> e.getValue().active())
                .map(Map.Entry::getKey)
                .sorted()
                .toList();
    }

    public FilteredOdds filter(List<OddsEventResponse> events) {
        var approved = new ArrayList<ApprovedEvent>();
        var unknownKeys = new TreeSet<String>();
        int unknown = 0;
        int inactive = 0;
        for(OddsEventResponse event : events) {
            var books = new ArrayList<ApprovedBook>();
            for(BookmakerResponse bookmaker : event.bookmakers()) {
                Book book = byProviderKey.get(bookmaker.key());   // match on key only; title is ignored
                if(book == null) {
                    unknown++;
                    unknownKeys.add(bookmaker.key());
                    continue;
                }
                if(!book.active()) {
                    inactive++;
                    continue;
                }
                books.add(new ApprovedBook(book, bookmaker));
            }
            approved.add(new ApprovedEvent(event.id(), event.commenceTime(), event.homeTeam(), event.awayTeam(), List.copyOf(books)));
        }
        return new FilteredOdds(List.copyOf(approved), unknown, inactive, Set.copyOf(unknownKeys));
    }
}
