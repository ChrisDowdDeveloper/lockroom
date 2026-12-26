package com.lockroom.api.odds.internal.repository;

import com.lockroom.api.odds.internal.entity.Sportsbook;
import com.lockroom.api.odds.internal.provider.OddsProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class SportsbookCatalog {
    private final SportsbookRepository books;

    public SportsbookCatalog(SportsbookRepository books) { this.books = books; }

    @Transactional(readOnly = true)
    public BookCatalog load(String namespace) {
        var byKey = new HashMap<String, BookCatalog.Book>();
        for (Sportsbook s : books.findAll()) {
            Object key = s.getProviderKeys() == null ? null : s.getProviderKeys().get(namespace);
            if (!(key instanceof String providerKey) || providerKey.isBlank()) continue;   // not mapped for this provider
            byKey.put(providerKey, new BookCatalog.Book(
                    s.getId(), s.getCode(), s.getName(), Boolean.TRUE.equals(s.getActive())));
        }
        return new BookCatalog(namespace, byKey);
    }

    public record BookCatalog(String namespace, Map<String, Book> byProviderKey) {
        public record Book(UUID id, String code, String name, boolean active) {}
        public record ApprovedBook(Book sportsbook, List<OddsProvider.Market> markets) {}
        public record ApprovedEvent(String providerEventId, Instant commenceTime, String homeTeam, String awayTeam, List<ApprovedBook> books) {}
        public record FilteredOdds(List<ApprovedEvent> events, int skippedUnknown, int skippedInactive, Set<String> unknownKeys) {}
        public BookCatalog { byProviderKey = Map.copyOf(byProviderKey); }

        // The keys to send as the request's bookmakers filter.
        public List<String> activeProviderKeys() {
            return byProviderKey.entrySet().stream().filter(e -> e.getValue().active()).map(Map.Entry::getKey).sorted().toList();
        }

        public FilteredOdds filter(List<OddsProvider.OddsEvent> events) {
            var approved = new ArrayList<ApprovedEvent>();
            var unknownKeys = new TreeSet<String>();
            int unknown = 0, inactive = 0;
            for (OddsProvider.OddsEvent event : events) {
                var books = new ArrayList<ApprovedBook>();
                for (OddsProvider.Bookmaker bookmaker : event.bookmakers()) {
                    Book book = byProviderKey.get(bookmaker.key());   // key only; title is ignored
                    if (book == null) { unknown++; unknownKeys.add(bookmaker.key()); continue; }
                    if (!book.active()) { inactive++; continue; }
                    books.add(new ApprovedBook(book, bookmaker.markets()));
                }
                approved.add(new ApprovedEvent(event.id(), event.commenceTime(),
                        event.homeTeam(), event.awayTeam(), List.copyOf(books)));
            }
            return new FilteredOdds(List.copyOf(approved), unknown, inactive, Set.copyOf(unknownKeys));
        }
    }

}
