package com.lockroom.api;

import com.lockroom.api.accounts.internal.entity.AppUser;
import com.lockroom.api.accounts.internal.repository.AppUserRepository;
import com.lockroom.api.football.internal.entity.Season;
import com.lockroom.api.football.internal.entity.SeasonTeam;
import com.lockroom.api.football.internal.entity.SeasonTeamId;
import com.lockroom.api.football.internal.entity.Team;
import com.lockroom.api.football.internal.repository.SeasonTeamRepository;
import com.lockroom.api.football.internal.repository.TeamRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class PersistenceSchemaTests {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:17-alpine").withDatabaseName("lockroom_schema_test");

    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManagerFactory emf;
    @Autowired EntityManager em;
    @Autowired ApplicationContext context;
    @Autowired DataSource dataSource;
    @Autowired AppUserRepository users;
    @Autowired TeamRepository teams;
    @Autowired SeasonTeamRepository seasonTeams;

    private static String fixture(String name) throws IOException {
        try (var input = new ClassPathResource("lockroom/" + name).getInputStream()) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static Set<String> lines(String name) throws IOException {
        return fixture(name).lines().filter(s -> !s.isBlank()).collect(Collectors.toSet());
    }

    @Test
    void allMigrationsAndDomainObjectsExist() throws Exception {
        List<String> actual = jdbc.queryForList("""
            SELECT version FROM flyway_schema_history
            WHERE success AND version IS NOT NULL ORDER BY installed_rank
            """, String.class);
        assertEquals(IntStream.rangeClosed(1, 17).mapToObj(Integer::toString).toList(), actual);
        Set<String> tables = new HashSet<>(jdbc.queryForList("""
            SELECT table_name FROM information_schema.tables
             WHERE table_schema = 'public' AND table_type = 'BASE TABLE'
            """, String.class));
        Set<String> domain = lines("domain-primary-keys.txt").stream()
                .map(s -> s.split("[|]", 2)[0]).collect(Collectors.toSet());
        Set<String> expected = new HashSet<>(domain);
        expected.addAll(Set.of("event_publication", "flyway_schema_history"));
        assertEquals(expected, tables);
        assertEquals(Set.of("v_group_week_score", "v_group_season_score"),
                new HashSet<>(jdbc.queryForList("""
                SELECT table_name FROM information_schema.views WHERE table_schema = 'public'
                """, String.class)));
        Set<String> mappings = emf.getMetamodel().getEntities().stream()
                .map(e -> e.getJavaType().getAnnotation(Table.class))
                .filter(java.util.Objects::nonNull).map(Table::name).collect(Collectors.toSet());
        assertEquals(domain, mappings);
        assertEquals(41, emf.getMetamodel().getEntities().size());
        for (String type : lines("repositories.txt")) {
            assertNotNull(context.getBean(Class.forName(type)), type);
        }
    }

    @Test
    void tableColumnsAndPrimaryKeysMatchBaseline() throws Exception {
        Set<String> columns = new HashSet<>(jdbc.queryForList("""
            SELECT table_name || '|' || column_name || '|' || data_type || '|'
                || is_nullable || '|'
                || CASE WHEN data_type = 'numeric' THEN numeric_precision::text ELSE '-' END || '|'
                || CASE WHEN data_type = 'numeric' THEN numeric_scale::text ELSE '-' END
            FROM information_schema.columns
            WHERE table_schema = 'public'
              AND table_name NOT IN ('event_publication', 'flyway_schema_history',
                       'v_group_week_score', 'v_group_season_score')
            """, String.class));
        assertEquals(lines("domain-columns.txt"), columns);
        Set<String> keys = new HashSet<>(jdbc.queryForList("""
            SELECT tc.table_name || '|' || string_agg(kcu.column_name, ',' ORDER BY kcu.ordinal_position)
             FROM information_schema.table_constraints tc
             JOIN information_schema.key_column_usage kcu
               ON tc.constraint_catalog = kcu.constraint_catalog
              AND tc.constraint_schema = kcu.constraint_schema
              AND tc.constraint_name = kcu.constraint_name
              AND tc.table_name = kcu.table_name
            WHERE tc.table_schema = 'public' AND tc.constraint_type = 'PRIMARY KEY'
              AND tc.table_name NOT IN ('flyway_schema_history', 'event_publication')
            GROUP BY tc.table_name
            """, String.class));
        assertEquals(lines("domain-primary-keys.txt"), keys);
    }

    @Test
    void namedConstraintsAndIndexesAreValid() throws Exception {
        Set<String> constraints = new HashSet<>(jdbc.queryForList("""
            SELECT c.conname FROM pg_constraint c JOIN pg_namespace n ON n.oid = c.connamespace
            WHERE n.nspname = 'public' AND c.convalidated
            """, String.class));
        assertTrue(constraints.containsAll(lines("named-constraints.txt")));
        Set<String> indexes = new HashSet<>(jdbc.queryForList("""
            SELECT i.relname FROM pg_index x JOIN pg_class i ON i.oid = x.indexrelid
            JOIN pg_namespace n ON n.oid = i.relnamespace
            WHERE n.nspname = 'public' AND x.indisvalid AND x.indisready
            """, String.class));
        assertTrue(indexes.containsAll(lines("named-indexes.txt")));
        for (String name : List.of("uq_user_sportsbook_primary", "uq_pick_weekly_lock",
                "uq_insight_request_slot", "uq_insight_request_active_game",
                "uq_team_espn_provider_id", "uq_player_espn_provider_id", "uq_game_espn_provider_id", "uq_sportsbook_the_odds_api_key")) {
            assertEquals(Boolean.TRUE, jdbc.queryForObject("""
                SELECT x.indisunique AND x.indpred IS NOT NULL FROM pg_index x
                JOIN pg_class i ON i.oid = x.indexrelid
                JOIN pg_namespace n ON n.oid = i.relnamespace
                WHERE n.nspname = 'public' AND i.relname = ?
                """, Boolean.class, name));
        }
        assertEquals(Boolean.TRUE, jdbc.queryForObject("""
            SELECT x.indisunique AND x.indnullsnotdistinct FROM pg_index x
            JOIN pg_class i ON i.oid = x.indexrelid
            JOIN pg_namespace n ON n.oid = i.relnamespace
            WHERE n.nspname = 'public' AND i.relname = 'uq_odds_quote_contract'
            """, Boolean.class));
    }

    @Test
    @Transactional
    void uuidEnumJsonAndCompositeIdRoundTrip() {
        String tag = UUID.randomUUID().toString().replace("-", "");
        AppUser user = users.save(new AppUser("test", tag, "test_" + tag, "Test User"));
        Season season = new Season(2200, Instant.now(), Season.Status.UPCOMING);
        em.persist(season);
        Team team = teams.save(new Team("T" + tag, "Test Team", Map.of("test", tag), true));
        em.flush();
        UUID userId = user.getId();
        assertNotNull(userId);
        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());
        SeasonTeamId id = new SeasonTeamId(season.getId(), team.getId());
        em.persist(new SeasonTeam(id.seasonId, id.teamId));
        em.flush();
        em.clear();
        assertEquals(AppUser.Status.ACTIVE, users.findById(userId).orElseThrow().getStatus());
        assertEquals(userId, users.findByUsernameIgnoreCase(("test_" + tag).toUpperCase(java.util.Locale.ROOT))
                .orElseThrow().getId());
        assertEquals(tag, teams.findById(id.teamId).orElseThrow().getProviderKeys().get("test"));
        assertTrue(seasonTeams.findById(id).isPresent());
    }

    @Test
    void originalConstraintAndScoreSmokeChecksPass() throws Exception {
        String script = fixture("constraint-smoke-test.sql");
        int start = script.indexOf("DO $test$");
        int end = script.lastIndexOf("$test$;");
        assertTrue(start >= 0 && end > start, "Missing PL/pgSQL test block");
        try (Connection connection = dataSource.getConnection()) {
            assertEquals("lockroom_schema_test", connection.getCatalog());
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                statement.execute(script.substring(start, end + "$test$;".length()));
            } finally {
                connection.rollback();
            }
        }
    }
}
