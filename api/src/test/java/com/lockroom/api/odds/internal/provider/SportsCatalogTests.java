package com.lockroom.api.odds.internal.provider;

import com.lockroom.api.odds.internal.repository.SportsbookCatalog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
class SportsbookCatalogTests {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer DB =
            new PostgreSQLContainer("postgres:17-alpine").withDatabaseName("lockroom_odds_test");
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    SportsbookCatalog catalog;

    @BeforeEach
    void restore() {   // undo anything a test changed
        jdbc.update("UPDATE sportsbook SET active = true, provider_keys = provider_keys - 'other' "
                + "WHERE provider_keys->>'the_odds_api' IS NOT NULL");
    }

    @Test void reseedingKeepsOneRowPerCodeSameIdsAndRespectsManualChanges() throws Exception {
        Map<String, UUID> before = ids();
        assertEquals(List.of("BETMGM", "BETRIVERS", "DRAFTKINGS", "FANDUEL"), List.copyOf(before.keySet()));

        jdbc.update("UPDATE sportsbook SET active = false, "
                + "provider_keys = provider_keys || '{\"other\":\"x\"}' WHERE code = 'BETRIVERS'");
        String seed = seedStatement();
        jdbc.execute(seed);
        jdbc.execute(seed);

        assertEquals(before, ids());                                  // same rows, same UUIDs
        assertEquals(Boolean.FALSE, jdbc.queryForObject(              // not silently re-enabled
                "SELECT active FROM sportsbook WHERE code = 'BETRIVERS'", Boolean.class));
        assertEquals("x", jdbc.queryForObject(                        // other namespaces kept
                "SELECT provider_keys->>'other' FROM sportsbook WHERE code = 'BETRIVERS'", String.class));
    }

    @Test
    void providerKeysAreUniqueAndWellFormed() {
        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update(
                "INSERT INTO sportsbook (code, name, provider_keys, active) "
                        + "VALUES ('DK_COPY', 'Copy', '{\"the_odds_api\":\"draftkings\"}', true)"));
        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update(
                "INSERT INTO sportsbook (code, name, provider_keys, active) "
                        + "VALUES ('BAD', 'Bad', '{\"the_odds_api\":\"Not Valid!\"}', true)"));
    }

    @Test void catalogLoadsTheFourActiveBooks() {
        assertEquals(List.of("betmgm", "betrivers", "draftkings", "fanduel"),
                catalog.load("the_odds_api").activeProviderKeys());
    }

    private Map<String, UUID> ids() {
        var map = new TreeMap<String, UUID>();
        jdbc.query("SELECT code, id FROM sportsbook WHERE provider_keys->>'the_odds_api' IS NOT NULL",
                rs -> { map.put(rs.getString(1), rs.getObject(2, UUID.class)); });
        return map;
    }

    private static String seedStatement() throws IOException {
        try (var in = new ClassPathResource("db/migration/V17__seed_sportsbook_catalog.sql").getInputStream()) {
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            return sql.substring(sql.indexOf("INSERT INTO sportsbook"));
        }
    }
}
