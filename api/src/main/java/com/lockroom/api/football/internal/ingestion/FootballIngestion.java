package com.lockroom.api.football.internal.ingestion;

import com.lockroom.api.football.GameResultRecorded;
import com.lockroom.api.football.GameScheduleChanged;
import com.lockroom.api.football.WeekScheduleFinalized;
import com.lockroom.api.football.internal.provider.NflDataProvider;
import com.lockroom.api.football.internal.provider.NflDataProvider.*;
import com.lockroom.api.football.internal.provider.ProviderFailure;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FootballIngestion {
    private final JdbcTemplate db;
    private final NflDataProvider provider;
    private final ApplicationEventPublisher events;

    public FootballIngestion(JdbcTemplate db, NflDataProvider provider, ApplicationEventPublisher events) {
        this.db = db; this.provider = provider; this.events = events;
    }

    private void serialize() {
        // Same lock for all ingestion commands, including provider fetch. Avoid out-of-order
        // snapshots between one-shot jobs. No application rows are locked during the fetch.
        db.execute("SET LOCAL lock_timeout = '10s'");
        db.execute("SELECT pg_advisory_xact_lock(70500059)");
        if (!"espn".equals(provider.namespace())) throw fail("Provider mapping not configured");
    }

    @Transactional
    public int syncTeams() {
        serialize();
        NflTeams.verify(provider.teams());
        for (NflTeams.Team team : NflTeams.ALL) {
            List<UUID> existing = db.queryForList("SELECT id FROM team WHERE provider_keys->>'espn' = ?", UUID.class, team.id());
            List<UUID> byCode = db.queryForList("SELECT id FROM team WHERE code = ?", UUID.class, team.code());
            if (!existing.isEmpty() && !existing.equals(byCode)) throw fail("ESPN franchise already assigned to a different code");
            if (byCode.isEmpty()) {
                db.update("""
                    INSERT INTO team (code,name,provider_keys,active)
                    VALUES (?,?,jsonb_build_object('espn',CAST(? AS text)),true)
                    """, team.code(), team.name(), team.id());
            } else {
                String mapped = db.queryForObject("SELECT provider_keys->>'espn' FROM team WHERE id=?", String.class, byCode.getFirst());
                if (mapped != null && !mapped.equals(team.id())) throw fail("Conflicting team mapping");
                db.update("""
                    UPDATE team SET name=?,active=true,provider_keys=provider_keys || jsonb_build_object('espn',CAST(? AS text))
                    WHERE id=? AND (name IS DISTINCT FROM ? OR NOT active OR provider_keys->>'espn' IS DISTINCT FROM ?)
                    """, team.name(), team.id(), byCode.getFirst(), team.name(), team.id());
            }
        }
        return NflTeams.ALL.size();
    }

    public record ImportSummary(int season, Phase phase, int week, int games,
                                int changedSchedules, int newResults, boolean scheduleComplete) {}
    public record ReviewedInjury(InjurySuggestion suggestion, UUID teamId, UUID playerId) {}

    /** No writes or player auto-creation. Missing identity remains null, never "healthy". */
    @Transactional(readOnly = true)
    public List<ReviewedInjury> previewInjuries() {
        if (!"espn".equals(provider.namespace())) throw fail("Provider mapping not configured");
        return provider.injuries().stream().map(i -> new ReviewedInjury(i,
                idByEspn("team",i.teamId()), idByEspn("player",i.athleteId()))).toList();
    }

    @Transactional
    public ImportSummary syncWeek(int year, Phase phase, int number, Integer expectedGames, boolean correction) {
        validateRequest(year, phase, number, expectedGames);
        serialize();
        WeekSnapshot snapshot = provider.week(year, phase, number);
        validateSnapshot(snapshot,year,phase,number,expectedGames);
        Instant now = Instant.now();
        UUID correlation = UUID.randomUUID();
        Instant first = snapshot.games().stream().map(GameFact::kickoff).min(Instant::compareTo).orElseThrow();
        Instant last = snapshot.games().stream().map(GameFact::kickoff).max(Instant::compareTo).orElseThrow();
        Map<String, UUID> teamIds = verifiedTeamIds();
        for (GameFact game : snapshot.games()) {
            if (!teamIds.containsKey(game.homeId()) || !teamIds.containsKey(game.awayId()))
                throw fail("Game references a non-franchise team; reconcile exhibition or mapping");
        }

        SeasonRow season = season(year, phase, number, first, now, teamIds.values());
        WeekRow week = findWeek(season.id(),phase,number);
        boolean freshWeek = week == null;
        Instant end = last.plus(Duration.ofHours(6)); // operational window, not an official final whistle
        if (freshWeek) {
            UUID id = UUID.randomUUID();
            db.update("""
                INSERT INTO week (id,season_id,phase,week_number,sequence,starts_at,ends_at,
                    schedule_complete,schedule_revision,status)
                VALUES (?,?,?,?,?,?,?,false,0,'UPCOMING')
                """, id,season.id(),phase.name(),number,
                    phase == Phase.REGULAR ? number : 18 + number, ts(first),ts(end));
            week = new WeekRow(id,first,end,false,0,"UPCOMING");
        }
        UUID weekId = week.id();
        Set<String> incoming = new HashSet<>();
        for (GameFact g : snapshot.games()) incoming.add(g.id());
        List<String> stored = db.queryForList("SELECT provider_keys->>'espn' FROM game WHERE week_id=?",String.class,weekId);
        if (stored.stream().anyMatch(x -> x == null || !incoming.contains(x)))
            throw fail("Previously known game is missing or unmapped; no week changes applied");

        int scheduleChanges = 0, resultChanges = 0;
        boolean newGame = false;
        for (GameFact g : snapshot.games().stream().sorted(Comparator.comparing(GameFact::id)).toList()) {
            UUID home = teamIds.get(g.homeId()), away = teamIds.get(g.awayId());
            GameRow old = findGame(g.id());
            if (old != null && (!old.season().equals(season.id()) || !old.week().equals(weekId) ||
                    !old.home().equals(home) || !old.away().equals(away)))
                throw fail("Provider game moved week/season or participants; explicit reconciliation required");
            boolean inserted = old == null;
            if (inserted) {
                newGame = true;
                UUID id = UUID.randomUUID();
                // Do not temporarily insert a FINAL without scores, and never leave a result without a revision.
                db.update("""
                    INSERT INTO game (id,season_id,week_id,home_team_id,away_team_id,kickoff_at,
                        status,schedule_revision,result_revision,provider_keys,stats_complete,stats_revision)
                    VALUES (?,?,?,?,?,?,'SCHEDULED',0,0,jsonb_build_object('espn',CAST(? AS text)),false,0)
                    """, id, season.id(), weekId, home, away, ts(g.kickoff()), g.id());
                old = new GameRow(id,season.id(),weekId,home,away,g.kickoff(),"SCHEDULED",0,0,null,null,null);
            }
            Change change = updateGame(old,g,inserted,correction,now,correlation);
            if (change.schedule()) scheduleChanges++;
            if (change.result()) resultChanges++;
        }
        // Derive calendar bounds from accepted kickoff facts, including retained postponed kickoff.
        first = db.queryForObject("SELECT min(kickoff_at) FROM game WHERE week_id=?", Timestamp.class,weekId).toInstant();
        last = db.queryForObject("SELECT max(kickoff_at) FROM game WHERE week_id=?", Timestamp.class,weekId).toInstant();
        end = last.plus(Duration.ofHours(6));
        Instant start = freshWeek || now.isBefore(week.start()) ? first : week.start();
        // A week that has begun keeps its original start; its operational end never shrinks.
        Instant weekEnd = now.isBefore(week.start()) || freshWeek ? end :
                (end.isAfter(week.end()) ? end : week.end());
        if (!weekEnd.isAfter(start)) weekEnd = start.plusSeconds(1);
        boolean complete = expectedGames != null || (week.complete() && !newGame);
        boolean terminal = snapshot.games().stream().allMatch(g -> terminal(g.status().name()));
        String status = complete && terminal ? "FINAL" :
                (!now.isBefore(start) || snapshot.games().stream().anyMatch(g ->
                        g.status() == GameStatus.IN_PROGRESS || terminal(g.status().name())) ? "ACTIVE" : "UPCOMING");
        boolean changed = freshWeek || scheduleChanges > 0 || !start.equals(week.start()) ||
                !weekEnd.equals(week.end()) || complete != week.complete() || !status.equals(week.status());
        if (changed) {
            long revision = week.revision() + 1;
            db.update("""
                UPDATE week SET starts_at=?,ends_at=?,schedule_complete=?,schedule_revision=?,status=? WHERE id=?
                """,ts(start),ts(weekEnd),complete,revision,status,weekId);
            if (complete) events.publishEvent(new WeekScheduleFinalized(UUID.randomUUID(),now,1,
                    correlation,weekId,season.id(),revision));
        }
        return new ImportSummary(year,phase,number,snapshot.games().size(),scheduleChanges,resultChanges,complete);
    }

    private Change updateGame(GameRow old, GameFact fact, boolean inserted, boolean correction,
                              Instant now, UUID correlation) {
        String status = fact.status().name();
        boolean oldTerminal = terminal(old.status());
        boolean newTerminal = terminal(status);
        boolean scoreChanged = !Objects.equals(old.homeScore(),fact.homeScore()) ||
                !Objects.equals(old.awayScore(),fact.awayScore());
        boolean resultChanged = newTerminal
                ? !oldTerminal || !old.status().equals(status) || scoreChanged
                : oldTerminal;
        if (oldTerminal && (resultChanged || !old.kickoff().equals(fact.kickoff())) && !correction)
            throw fail("Terminal game changed; verify official correction before importing");
        if ("IN_PROGRESS".equals(old.status()) && "SCHEDULED".equals(status) && !correction)
            throw fail("Live game reverted to scheduled; manual review required");
        // Retain original kickoff for unresolved postponement. A later SCHEDULED payload can move it.
        Instant kickoff = "POSTPONED".equals(status) && !inserted ? old.kickoff() : fact.kickoff();
        boolean scheduleChanged = inserted || !old.kickoff().equals(kickoff) || !old.status().equals(status);
        long scheduleRevision = old.scheduleRevision() + (scheduleChanged ? 1 : 0);
        long resultRevision = old.resultRevision() + (resultChanged ? 1 : 0);
        Instant reveal = old.reveal();
        if (reveal == null && ("IN_PROGRESS".equals(status) || "FINAL".equals(status) ||
                (!inserted && !now.isBefore(old.kickoff()) && !old.kickoff().equals(kickoff)))) reveal = now;
        if (scheduleChanged || scoreChanged || resultChanged || !Objects.equals(reveal,old.reveal())) {
            db.update("""
                UPDATE game SET kickoff_at=?,status=?,schedule_revision=?,result_revision=?,revealed_at=?,
                    home_score=?,away_score=? WHERE id=?
                """,ts(kickoff),status,scheduleRevision,resultRevision,ts(reveal),
                    fact.homeScore(),fact.awayScore(),old.id());
        }
        if (scheduleChanged) events.publishEvent(new GameScheduleChanged(UUID.randomUUID(),now,1,
                correlation,old.id(),old.week(),old.season(),scheduleRevision,inserted ? null : old.kickoff(),kickoff,status));
        if (resultChanged) {
            String revisionStatus = newTerminal ? status : "RETRACTED";
            Integer hs = "FINAL".equals(revisionStatus) ? fact.homeScore() : null;
            Integer as = "FINAL".equals(revisionStatus) ? fact.awayScore() : null;
            // ESPN site feed exposes no reliable result version. Include prior local revision so
            // A -> B -> A corrections remain distinct; identical current facts are no-ops.
            String fingerprint = sha256("espn|" + fact.id() + "|" + old.resultRevision() + "|" +
                    revisionStatus + "|" + hs + "|" + as);
            db.update("""
                INSERT INTO game_result_revision
                  (game_id,revision,status,home_score,away_score,source_fingerprint,recorded_at)
                VALUES (?,?,?,?,?,?,?)
                """,old.id(),resultRevision,revisionStatus,hs,as,fingerprint,ts(now));
            events.publishEvent(new GameResultRecorded(UUID.randomUUID(),now,1,correlation,
                    old.id(),old.week(),old.season(),resultRevision,revisionStatus,hs,as));
        }
        return new Change(scheduleChanged,resultChanged);
    }

    private SeasonRow season(int year, Phase phase, int week, Instant first, Instant now, Collection<UUID> teams) {
        List<SeasonRow> rows = db.query("SELECT id,regular_start_at,status FROM season WHERE year=? FOR UPDATE",
                (rs,n) -> new SeasonRow(uuid(rs,"id"),time(rs,"regular_start_at"),rs.getString("status")),year);
        SeasonRow season;
        boolean weekOne = phase == Phase.REGULAR && week == 1;
        if (rows.isEmpty()) {
            if (!weekOne) throw fail("Initialize season by importing regular week 1 first");
            season = new SeasonRow(UUID.randomUUID(),first,now.isBefore(first) ? "UPCOMING" : "ACTIVE");
            db.update("INSERT INTO season (id,year,regular_start_at,status) VALUES (?,?,?,?)",
                    season.id(),year,ts(first),season.status());
        } else {
            season = rows.getFirst();
            Instant start = weekOne && now.isBefore(season.start()) ? first : season.start();
            String status = "UPCOMING".equals(season.status()) && !now.isBefore(start) ? "ACTIVE" : season.status();
            if (!start.equals(season.start()) || !status.equals(season.status()))
                db.update("UPDATE season SET regular_start_at=?,status=? WHERE id=?",ts(start),status,season.id());
        }
        for (UUID team : teams) db.update("INSERT INTO season_team (season_id,team_id) VALUES (?,?) ON CONFLICT DO NOTHING",season.id(),team);
        return season;
    }

    private Map<String,UUID> verifiedTeamIds() {
        Map<String,UUID> result = new HashMap<>();
        for (NflTeams.Team t : NflTeams.ALL) {
            List<UUID> ids = db.queryForList("SELECT id FROM team WHERE code=? AND provider_keys->>'espn'=? AND active",
                    UUID.class,t.code(),t.id());
            if (ids.size() != 1) throw fail("Run teams command and resolve all 32 franchise mappings first");
            result.put(t.id(),ids.getFirst());
        }
        return result;
    }

    private UUID idByEspn(String table, String id) {
        // Table is an internal constant from the two call sites above, never provider/user input.
        List<UUID> ids = db.queryForList("SELECT id FROM " + table + " WHERE provider_keys->>'espn'=?",UUID.class,id);
        return ids.isEmpty() ? null : ids.getFirst();
    }
    private WeekRow findWeek(UUID season, Phase phase, int number) {
        List<WeekRow> rows = db.query("""
            SELECT id,starts_at,ends_at,schedule_complete,schedule_revision,status FROM week
             WHERE season_id=? AND phase=? AND week_number=? FOR UPDATE
            """,(rs,n) -> new WeekRow(uuid(rs,"id"),time(rs,"starts_at"),time(rs,"ends_at"),
                        rs.getBoolean("schedule_complete"),rs.getLong("schedule_revision"),rs.getString("status")),
                season,phase.name(),number);
        return rows.isEmpty() ? null : rows.getFirst();
    }
    private GameRow findGame(String providerId) {
        List<GameRow> rows = db.query("""
            SELECT id,season_id,week_id,home_team_id,away_team_id,kickoff_at,status,schedule_revision,
                   result_revision,home_score,away_score,revealed_at
            FROM game WHERE provider_keys->>'espn'=? FOR UPDATE
            """,(rs,n) -> new GameRow(uuid(rs,"id"),uuid(rs,"season_id"),uuid(rs,"week_id"),
                        uuid(rs,"home_team_id"),uuid(rs,"away_team_id"),time(rs,"kickoff_at"),rs.getString("status"),
                        rs.getLong("schedule_revision"),rs.getLong("result_revision"),
                        rs.getObject("home_score",Integer.class),rs.getObject("away_score",Integer.class),time(rs,"revealed_at")),
                providerId);
        return rows.isEmpty() ? null : rows.getFirst();
    }

    private static void validateRequest(int year, Phase phase, int week, Integer expected) {
        if (year < 2021 || year > java.time.Year.now().getValue() + 1 || phase == null ||
                week < 1 || week > (phase == Phase.REGULAR ? 18 : 5) ||
                expected != null && (expected < 1 || expected > 16)) throw fail("Unsupported season, week or expected count");
    }
    private static void validateSnapshot(WeekSnapshot s, int year, Phase phase, int week, Integer expected) {
        if (s == null || s.season()!=year || s.phase()!=phase || s.week()!=week ||
                s.games().isEmpty() || s.games().size()>16 || expected!=null && expected!=s.games().size())
            throw fail("Incomplete or mismatched week snapshot");
        Set<String> ids = new HashSet<>();
        for (GameFact g : s.games()) {
            if (g.id()==null || !g.id().matches("[0-9]{1,20}") || !ids.add(g.id()) ||
                    g.homeId()==null || g.awayId()==null || g.homeId().equals(g.awayId()) ||
                    g.kickoff()==null || g.status()==null ||
                    g.kickoff().isBefore(Instant.parse(year+"-08-01T00:00:00Z")) ||
                    !g.kickoff().isBefore(Instant.parse((year+1)+"-04-01T00:00:00Z")) ||
                    (g.homeScore()==null)!=(g.awayScore()==null) ||
                    (g.homeScore()!=null && (g.homeScore()<0 || g.awayScore()<0 || g.homeScore()>999 || g.awayScore()>999)) ||
                    (g.status()==GameStatus.FINAL && g.homeScore()==null) ||
                    (g.status()!=GameStatus.FINAL && g.status()!=GameStatus.IN_PROGRESS && g.homeScore()!=null))
                throw fail("Invalid normalized game fact");
        }
    }
    private static boolean terminal(String status) { return "FINAL".equals(status) || "CANCELLED".equals(status); }
    private static ProviderFailure fail(String message) { return new ProviderFailure(message); }
    private static Timestamp ts(Instant t) { return t==null ? null : Timestamp.from(t); }
    private static Instant time(ResultSet rs,String col) throws SQLException {
        Timestamp t=rs.getTimestamp(col); return t==null ? null : t.toInstant();
    }
    private static UUID uuid(ResultSet rs,String col) throws SQLException { return rs.getObject(col,UUID.class); }
    private static String sha256(String value) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
    private record SeasonRow(UUID id,Instant start,String status) {}
    private record WeekRow(UUID id,Instant start,Instant end,boolean complete,long revision,String status) {}
    private record GameRow(UUID id,UUID season,UUID week,UUID home,UUID away,Instant kickoff,
                           String status,long scheduleRevision,long resultRevision,Integer homeScore,Integer awayScore,Instant reveal) {}
    private record Change(boolean schedule,boolean result) {}
}
