package com.lockroom.api.football.internal.provider;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Component
public class EspnNflDataProvider implements NflDataProvider {
    private final JsonMapper mapper;
    private final EspnTransport http;

    @Autowired
    public EspnNflDataProvider(JsonMapper mapper) {
        this(mapper, URI.create("https://site.api.espn.com/apis/site/v2/sports/football/nfl/"));
    }

    EspnNflDataProvider(JsonMapper mapper, URI base) {
        this.mapper = mapper;
        this.http = new EspnTransport(base);
    }

    @Override public String namespace() { return "espn"; }

    @Override
    public List<TeamReference> teams() {
        JsonNode root = read("teams?limit=100");
        JsonNode sports = array(root, "sports");
        if (sports.size() != 1) throw bad("Unexpected sports catalog");
        JsonNode leagues = array(sports.get(0), "leagues");
        if (leagues.size() != 1) throw bad("Unexpected leagues catalog");
        var result = new ArrayList<TeamReference>();
        var seen = new HashSet<String>();
        for (JsonNode wrapped : array(leagues.get(0), "teams")) {
            JsonNode team = wrapped.path("team");
            String id = id(team, "id");
            if (!seen.add(id)) throw bad("Repeated team identity");
            result.add(new TeamReference(id, text(team, "abbreviation", 12),
                    text(team, "displayName", 120)));
        }
        return List.copyOf(result);
    }

    @Override
    public WeekSnapshot week(int season, Phase phase, int week) {
        if (season < 2021 || season > 2100 || week < 1 ||
                week > (phase == Phase.REGULAR ? 18 : 5)) throw bad("Unsupported NFL season/week");
        int type = phase == Phase.REGULAR ? 2 : 3;
        JsonNode root = read("scoreboard?dates=" + season + "&seasontype=" + type + "&week=" + week + "&limit=100");
        if (num(root.path("season"), "year") != season ||
                num(root.path("season"), "type") != type ||
                num(root.path("week"), "number") != week) throw bad("Scoreboard did not match requested season/phase/week");
        var result = new ArrayList<GameFact>();
        var seen = new HashSet<String>();
        for (JsonNode event : array(root, "events")) {
            if (num(event.path("season"), "year") != season || num(event.path("season"), "type") != type)
                throw bad("Event season/phase mismatch");
            if (event.has("week") && num(event.path("week"), "number") != week)
                throw bad("Event week mismatch");
            String eventId = id(event, "id");
            if (!seen.add(eventId)) throw bad("Repeated game identity");
            JsonNode competitions = array(event, "competitions");
            if (competitions.size() != 1) throw bad("Expected one NFL competition");
            JsonNode competition = competitions.get(0);
            Instant kickoff = instant(competition, "date");
            if (competition.has("dateValid") && !competition.path("dateValid").asBoolean(false))
                throw bad("Unconfirmed kickoff; reconcile manually");
            JsonNode competitors = array(competition, "competitors");
            if (competitors.size() != 2) throw bad("Expected two NFL teams");
            JsonNode home = null, away = null;
            for (JsonNode competitor : competitors) {
                switch (text(competitor, "homeAway", 10)) {
                    case "home" -> { if (home != null) throw bad("Duplicate home"); home = competitor; }
                    case "away" -> { if (away != null) throw bad("Duplicate away"); away = competitor; }
                    default -> throw bad("Unknown competitor side");
                }
            }
            if (home == null || away == null) throw bad("Missing side");
            String homeId = id(home.path("team"), "id"), awayId = id(away.path("team"), "id");
            if (homeId.equals(awayId)) throw bad("Same team on both sides");
            JsonNode status = competition.path("status").path("type");
            // Competition status is preferred; event status is a documented fallback observation.
            if (status.isMissingNode()) status = event.path("status").path("type");
            GameStatus state = normalizeStatus(status);
            Integer hs = null, as = null;
            if (state == GameStatus.FINAL || state == GameStatus.IN_PROGRESS) {
                hs = score(home); as = score(away);
                if ((hs == null) != (as == null) || (state == GameStatus.FINAL && hs == null))
                    throw bad("Final or live score incomplete");
            }
            result.add(new GameFact(eventId, homeId, awayId, kickoff, state, hs, as));
        }
        if (result.isEmpty() || result.size() > 16) throw bad("Empty or unexpected NFL week; no data written");
        return new WeekSnapshot(season, phase, week, result);
    }

    static GameStatus normalizeStatus(JsonNode type) {
        String name = text(type, "name", 80).toUpperCase(Locale.ROOT);
        String state = text(type, "state", 10);
        return switch (name) {
            case "STATUS_SCHEDULED" -> { requireState(state, "pre"); yield GameStatus.SCHEDULED; }
            case "STATUS_POSTPONED", "STATUS_DELAYED", "STATUS_SUSPENDED" -> GameStatus.POSTPONED;
            case "STATUS_IN_PROGRESS", "STATUS_HALFTIME", "STATUS_END_PERIOD",
                 "STATUS_OVERTIME" -> { requireState(state, "in"); yield GameStatus.IN_PROGRESS; }
            case "STATUS_FINAL", "STATUS_FINAL_OVERTIME", "STATUS_FINAL_OT" -> {
                requireState(state, "post");
                if (!type.path("completed").isBoolean() || !type.path("completed").asBoolean())
                    throw bad("Final status not marked completed");
                yield GameStatus.FINAL;
            }
            case "STATUS_CANCELED", "STATUS_CANCELLED" -> GameStatus.CANCELLED;
            default -> throw bad("Unrecognized ESPN status; manual review required");
        };
    }

    @Override
    public List<InjurySuggestion> injuries() {
        JsonNode root = read("injuries");
        List<InjurySuggestion> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (JsonNode team : array(root, "injuries")) {
            String teamId = id(team, "id");
            for (JsonNode injury : array(team, "injuries")) {
                JsonNode athlete = injury.path("athlete");
                String athleteId = id(athlete, "id");
                String status = text(injury, "status", 80);
                Instant date = null;
                if (injury.hasNonNull("date")) {
                    String value = text(injury, "date", 40);
                    try { date = value.length() == 10
                            ? LocalDate.parse(value).atStartOfDay(ZoneOffset.UTC).toInstant()
                            : OffsetDateTime.parse(value).toInstant(); }
                    catch (RuntimeException ex) { throw bad("Unknown injury report date"); }
                }
                String name = text(athlete, "displayName", 120);
                String key = teamId + ":" + athleteId + ":" + status + ":" + date;
                if (seen.add(key)) result.add(new InjurySuggestion(teamId, athleteId, name, status, date));
            }
        }
        return List.copyOf(result);
    }

    private JsonNode read(String path) {
        String body = http.get(path);
        try {
            JsonNode root = mapper.readTree(body);
            if (root == null || !root.isObject()) throw bad("Expected JSON object");
            return root;
        } catch (ProviderFailure ex) { throw ex; }
        catch (RuntimeException ex) { throw new ProviderFailure("Invalid ESPN JSON"); }
    }

    private static ProviderFailure bad(String s) { return new ProviderFailure(s); }

    private static JsonNode array(JsonNode parent, String field) {
        JsonNode value = parent.path(field);
        if (!value.isArray()) throw bad("Missing expected array: " + field);
        return value;
    }

    private static String text(JsonNode parent, String field, int max) {
        JsonNode value = parent.path(field);
        if (!value.isTextual()) throw bad("Missing text: " + field);
        String s = value.asText().strip();
        if (s.isEmpty() || s.length() > max || s.codePoints().anyMatch(Character::isISOControl))
            throw bad("Invalid text: " + field);
        return s;
    }

    private static String id(JsonNode node, String field) {
        JsonNode n = node.path(field);
        String value = n.isTextual() || n.isIntegralNumber() ? n.asText() : "";
        if (!value.matches("[0-9]{1,20}")) throw bad("Invalid ESPN identity");
        return value;
    }

    private static int num(JsonNode node, String field) {
        JsonNode n = node.path(field);
        if (!n.isIntegralNumber() || !n.canConvertToInt()) throw bad("Invalid number: " + field);
        return n.asInt();
    }

    private static Instant instant(JsonNode node, String field) {
        try { return OffsetDateTime.parse(text(node, field, 40)).toInstant(); }
        catch (RuntimeException ex) { throw bad("Invalid kickoff date"); }
    }

    private static Integer score(JsonNode side) {
        JsonNode n = side.path("score");
        if (n.isMissingNode() || n.isNull()) return null;
        String value = n.isTextual() || n.isIntegralNumber() ? n.asText() : "";
        if (!value.matches("[0-9]{1,3}")) throw bad("Invalid score");
        return Integer.parseInt(value);
    }

    private static void requireState(String value, String expected) {
        if (!expected.equals(value)) throw bad("Inconsistent ESPN status");
    }

}
