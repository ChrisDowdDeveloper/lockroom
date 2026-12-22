package com.lockroom.api.football.internal.ingestion;

import com.lockroom.api.football.internal.provider.NflDataProvider;
import com.lockroom.api.football.internal.provider.NflDataProvider.*;
import com.lockroom.api.football.internal.provider.ProviderFailure;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
@Import(FootballIngestionTests.FakeConfiguration.class)
class FootballIngestionTests {
    private static final Instant START = Instant.parse("2025-09-05T00:20:00Z");
    @Container @ServiceConnection static final PostgreSQLContainer DB =
            new PostgreSQLContainer("postgres:17-alpine").withDatabaseName("lockroom_football_test");
    @Autowired FootballIngestion ingestion;
    @Autowired JdbcTemplate jdbc;
    @Autowired FakeProvider fake;

    @TestConfiguration(proxyBeanMethods=false)
    static class FakeConfiguration {
        @Bean @Primary FakeProvider fakeProvider() { return new FakeProvider(); }
    }
    static class FakeProvider implements NflDataProvider {
        WeekSnapshot data;
        boolean fail;
        @Override public String namespace(){return "espn";}
        @Override public List<TeamReference> teams(){
            return NflTeams.ALL.stream().map(t -> new TeamReference(t.id(),t.code(),t.name())).toList();
        }
        @Override public WeekSnapshot week(int year,Phase phase,int week) {
            if(fail) throw new ProviderFailure("Fixture provider unavailable"); return data;
        }
        @Override public List<InjurySuggestion> injuries() {
            return List.of(new InjurySuggestion("12","777","Fixture Player","Questionable",START));
        }
    }

    @BeforeEach void reset() {
        jdbc.update("DELETE FROM injury_report");
        jdbc.update("DELETE FROM game_result_revision");
        jdbc.update("DELETE FROM game");
        jdbc.update("DELETE FROM week");
        jdbc.update("DELETE FROM season_team");
        jdbc.update("DELETE FROM season");
        jdbc.update("DELETE FROM player");
        jdbc.update("DELETE FROM team");
        fake.fail=false; fake.data=null;
        ingestion.syncTeams();
    }

    @Test void teamReferenceAndProviderIndexesAreIdempotentAndUnique() {
        UUID chiefs=jdbc.queryForObject("SELECT id FROM team WHERE code='KC'",UUID.class);
        assertEquals(32,ingestion.syncTeams());
        assertEquals(32,count("team"));
        assertEquals(chiefs,jdbc.queryForObject("SELECT id FROM team WHERE provider_keys->>'espn'='12'",UUID.class));
        assertThrows(DataIntegrityViolationException.class,() -> jdbc.update("""
            INSERT INTO team(code,name,provider_keys,active) VALUES ('DUP','Duplicate','{"espn":"12"}',true)
            """));
        assertThrows(DataIntegrityViolationException.class,() -> jdbc.update("""
            INSERT INTO team(code,name,provider_keys,active) VALUES ('BAD','Invalid','{"espn":12}',true)
            """));
    }

    @Test void scheduleReplayAndReschedulePreserveGameAndWeekIdentity() {
        set(1,game("9001",START,GameStatus.SCHEDULED,null,null));
        var imported=sync(1,1,false);
        assertEquals(1,imported.changedSchedules()); assertTrue(imported.scheduleComplete());
        UUID id=gameId(); UUID week=jdbc.queryForObject("SELECT week_id FROM game",UUID.class);
        assertEquals(0,sync(1,1,false).changedSchedules());
        assertEquals(32,count("season_team"));
        set(1,game("9001",START.plusSeconds(86400),GameStatus.SCHEDULED,null,null));
        assertEquals(1,sync(1,1,false).changedSchedules());
        assertEquals(id,gameId());
        assertEquals(week,jdbc.queryForObject("SELECT week_id FROM game",UUID.class));
        assertEquals(2L,revision("schedule_revision"));
        assertEquals(START,jdbc.queryForObject("SELECT starts_at FROM week",java.sql.Timestamp.class).toInstant());
        set(2,game("9001",START.plusSeconds(86400),GameStatus.SCHEDULED,null,null));
        assertThrows(ProviderFailure.class,() -> sync(2,1,false));
        assertEquals(1,count("week"));
    }

    @Test void finalCorrectionRetractionAndReturnToPriorScoreAppendRevisions() {
        set(1,game("9001",START,GameStatus.IN_PROGRESS,7,3)); sync(1,1,false);
        assertEquals(0L,revision("result_revision"));
        set(1,game("9001",START,GameStatus.FINAL,24,21)); sync(1,1,false);
        assertEquals(1L,revision("result_revision"));
        assertEquals(0,sync(1,1,false).newResults());
        set(1,game("9001",START,GameStatus.FINAL,24,20));
        assertThrows(ProviderFailure.class,() -> sync(1,1,false));
        sync(1,1,true);
        set(1,game("9001",START,GameStatus.IN_PROGRESS,17,14)); sync(1,1,true);
        assertEquals("RETRACTED",jdbc.queryForObject("SELECT status FROM game_result_revision WHERE revision=3",String.class));
        set(1,game("9001",START,GameStatus.FINAL,24,21)); sync(1,1,false);
        assertEquals(4L,revision("result_revision"));
        assertEquals(4,count("game_result_revision"));
        assertEquals(4,jdbc.queryForObject("SELECT count(DISTINCT source_fingerprint) FROM game_result_revision",Integer.class));
        assertNotNull(jdbc.queryForObject("SELECT revealed_at FROM game",java.sql.Timestamp.class));
        assertEquals("FINAL",jdbc.queryForObject("SELECT status FROM week",String.class));
    }

    @Test void cancellationRecordsRevisionWithoutScoresAndNoDuplicate() {
        set(1,game("9001",START,GameStatus.CANCELLED,null,null)); sync(1,1,false);
        assertEquals(1L,revision("result_revision"));
        assertEquals("CANCELLED",jdbc.queryForObject("SELECT status FROM game_result_revision",String.class));
        assertNull(jdbc.queryForObject("SELECT home_score FROM game",Integer.class));
        assertEquals(0,sync(1,1,false).newResults());
    }

    @Test void failedAndTruncatedProviderPayloadsDoNotChangeCommittedFacts() {
        set(1,game("9001",START,GameStatus.SCHEDULED,null,null),
                new GameFact("9002","22","1",START.plusSeconds(86400),GameStatus.SCHEDULED,null,null));
        sync(1,2,false);
        fake.fail=true;
        assertThrows(ProviderFailure.class,() -> sync(1,null,false));
        fake.fail=false;
        set(1,game("9001",START,GameStatus.FINAL,17,10));
        assertThrows(ProviderFailure.class,() -> sync(1,null,false));
        assertEquals(2,count("game")); assertEquals(0,count("game_result_revision"));
        assertThrows(ProviderFailure.class,() -> sync(1,2,false));
        // The first row would be updated, but conflicting participants of second row roll back all changes.
        set(1,game("9001",START,GameStatus.FINAL,17,10),
                new GameFact("9002","1","22",START.plusSeconds(86400),GameStatus.SCHEDULED,null,null));
        assertThrows(ProviderFailure.class,() -> sync(1,2,false));
        assertEquals(0,count("game_result_revision"));
        assertEquals(2,jdbc.queryForObject("SELECT count(*) FROM game WHERE status='SCHEDULED'",Integer.class));
    }

    @Test void completenessRequiresExplicitExpectedCountAndInjuriesAreReadOnly() {
        set(1,game("9001",START,GameStatus.SCHEDULED,null,null));
        assertFalse(sync(1,null,false).scheduleComplete());
        assertTrue(sync(1,1,false).scheduleComplete());
        assertTrue(sync(1,null,false).scheduleComplete());
        var suggestion=ingestion.previewInjuries().getFirst();
        assertNotNull(suggestion.teamId()); assertNull(suggestion.playerId());
        UUID player=UUID.randomUUID();
        jdbc.update("INSERT INTO player(id,full_name,provider_keys,active) VALUES (?,?,'{\"espn\":\"777\"}',true)",player,"Fixture Player");
        assertEquals(player,ingestion.previewInjuries().getFirst().playerId());
        assertEquals(0,count("injury_report")); assertEquals(1,count("player"));
    }

    private FootballIngestion.ImportSummary sync(int week,Integer expected,boolean correction){
        return ingestion.syncWeek(2025,Phase.REGULAR,week,expected,correction);
    }
    private void set(int week,GameFact... games){fake.data=new WeekSnapshot(2025,Phase.REGULAR,week,List.of(games));}
    private GameFact game(String id,Instant kickoff,GameStatus status,Integer h,Integer a){
        return new GameFact(id,"27","12",kickoff,status,h,a);
    }
    private int count(String table){return jdbc.queryForObject("SELECT count(*) FROM "+table,Integer.class);}
    private UUID gameId(){return jdbc.queryForObject("SELECT id FROM game",UUID.class);}
    private long revision(String col){return jdbc.queryForObject("SELECT "+col+" FROM game",Long.class);}
}
