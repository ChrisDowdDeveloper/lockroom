package com.lockroom.api.football.internal.ingestion;

import com.lockroom.api.football.internal.provider.NflDataProvider.Phase;
import java.time.Year;
import java.util.Arrays;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Profiles;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "lockroom.football.ingest.command")
public class FootballImportRunner implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(FootballImportRunner.class);
    private static final String PREFIX = "lockroom.football.ingest.";
    private final FootballIngestion ingestion;
    private final Environment env;
    private final ConfigurableApplicationContext context;
    public FootballImportRunner(FootballIngestion ingestion, Environment env,
                                ConfigurableApplicationContext context) {
        this.ingestion = ingestion; this.env = env; this.context = context;
    }

    @Override public void run(ApplicationArguments args) throws Exception {
        if (!env.acceptsProfiles(Profiles.of("development")) || env.acceptsProfiles(Profiles.of("production","prod")))
            throw new IllegalStateException("Football one-shot commands require the development profile");
        switch (required("command").toLowerCase(Locale.ROOT)) {
            case "teams" -> log.info("Football team catalog verified: {} franchises",ingestion.syncTeams());
            case "week" -> {
                int year = integer("year");
                Phase phase = Phase.valueOf(required("phase").toUpperCase(Locale.ROOT));
                int week = integer("week");
                Integer expected = env.getProperty(PREFIX+"expected-games",Integer.class);
                boolean corrections = env.getProperty(PREFIX+"allow-corrections",Boolean.class,false);
                report(ingestion.syncWeek(year,phase,week,expected,corrections));
            }
            case "history" -> {
                int year = integer("year");
                if (year < 2021 || year >= Year.now().getValue())
                    throw new IllegalArgumentException("History requires a prior season from 2021 onward");
                // Validate the entire operator-selected postseason list before making writes.
                String raw = env.getProperty(PREFIX+"postseason-weeks","");
                int[] post = raw.isBlank() ? new int[0] :
                        Arrays.stream(raw.split(",",-1)).map(String::trim).mapToInt(Integer::parseInt).sorted().toArray();
                if (Arrays.stream(post).anyMatch(n -> n < 1 || n > 5) ||
                        Arrays.stream(post).distinct().count() != post.length)
                    throw new IllegalArgumentException("Invalid postseason week selection");
                if (env.getProperty(PREFIX+"allow-corrections",Boolean.class,false))
                    throw new IllegalArgumentException("Corrections must use individual week command");
                if (env.getProperty(PREFIX+"expected-games") != null)
                    throw new IllegalArgumentException("Confirm expected game counts per week, not history");
                log.info("Football team catalog verified: {} franchises",ingestion.syncTeams());
                for (int week=1; week<=18; week++) {
                    report(ingestion.syncWeek(year,Phase.REGULAR,week,null,false));
                    Thread.sleep(1000);
                }
                for (int week : post) {
                    report(ingestion.syncWeek(year,Phase.POSTSEASON,week,null,false));
                    Thread.sleep(1000);
                }
                log.info("History loaded; schedule completeness requires individual week review");
            }
            case "injuries" -> {
                var suggestions = ingestion.previewInjuries();
                long mapped = suggestions.stream().filter(s -> s.teamId()!=null && s.playerId()!=null).count();
                log.info("Injury suggestions only: total={}, mapped={}, not persisted",suggestions.size(),mapped);
                for (var s : suggestions) log.info("Injury review: ESPN athlete={} team={}, name={}, status={}, sourceDate={}, localPlayer={}, localTeam={}",
                        s.suggestion().athleteId(),s.suggestion().teamId(),s.suggestion().name(),s.suggestion().status(),
                        s.suggestion().reportedAt(),s.playerId(),s.teamId());
            }
            default -> throw new IllegalArgumentException("Unknown football ingest command");
        }
        // One-shot Compose container; normal API and CI never activate this runner.
        System.exit(SpringApplication.exit(context, () -> 0));
    }
    private String required(String name) {
        String value = env.getProperty(PREFIX+name);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Missing football ingest "+name);
        return value.strip();
    }
    private int integer(String name) { return Integer.parseInt(required(name)); }
    private static void report(FootballIngestion.ImportSummary summary) {
        log.info("Football ingestion committed: year={}, phase={}, week={}, games={}, scheduleChanges={}, resultChanges={}, complete={}",
                summary.season(),summary.phase(),summary.week(),summary.games(),summary.changedSchedules(),summary.newResults(),summary.scheduleComplete());
    }
}

