package com.lockroom.api.odds.internal.repository;

import com.lockroom.api.odds.internal.catalog.BookCatalog;
import com.lockroom.api.odds.internal.entity.Sportsbook;
import java.util.HashMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

/** Loads the approved sportsbook catalog for one provider namespace. Read-only: never creates books. */
@Service
public class SportsbookCatalog {
    private final SportsbookRepository books;

    public SportsbookCatalog(SportsbookRepository books) {
        this.books = books;
    }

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
}
