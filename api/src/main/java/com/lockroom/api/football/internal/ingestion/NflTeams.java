package com.lockroom.api.football.internal.ingestion;

import com.lockroom.api.football.internal.provider.NflDataProvider;
import com.lockroom.api.football.internal.provider.ProviderFailure;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class NflTeams {

    record Team(String id, String code, String name, Set<String> aliases) {
        boolean accepts(String value) { return code.equals(value) || aliases.contains(value); }
    }

    private static Team t(String id, String code, String name, String... aliases) {
        return new Team(id, code, name, Set.of(aliases));
    }

    static final List<Team> ALL = List.of(
            t("22","ARI","Arizona Cardinals"), t("1","ATL","Atlanta Falcons"),
            t("33","BAL","Baltimore Ravens"), t("2","BUF","Buffalo Bills"),
            t("29","CAR","Carolina Panthers"), t("3","CHI","Chicago Bears"),
            t("4","CIN","Cincinnati Bengals"), t("5","CLE","Cleveland Browns"),
            t("6","DAL","Dallas Cowboys"), t("7","DEN","Denver Broncos"),
            t("8","DET","Detroit Lions"), t("9","GB","Green Bay Packers"),
            t("34","HOU","Houston Texans"), t("11","IND","Indianapolis Colts"),
            t("30","JAX","Jacksonville Jaguars","JAC"), t("12","KC","Kansas City Chiefs"),
            t("13","LV","Las Vegas Raiders","OAK"), t("24","LAC","Los Angeles Chargers","SD"),
            t("14","LAR","Los Angeles Rams","LA","STL"), t("15","MIA","Miami Dolphins"),
            t("16","MIN","Minnesota Vikings"), t("17","NE","New England Patriots"),
            t("18","NO","New Orleans Saints"), t("19","NYG","New York Giants"),
            t("20","NYJ","New York Jets"), t("21","PHI","Philadelphia Eagles"),
            t("23","PIT","Pittsburgh Steelers"), t("26","SEA","Seattle Seahawks"),
            t("25","SF","San Francisco 49ers"), t("27","TB","Tampa Bay Buccaneers"),
            t("10","TEN","Tennessee Titans"), t("28","WAS","Washington Commanders","WSH","WFT")
    );

    static void verify(List<NflDataProvider.TeamReference> refs) {
        var seen = new HashSet<String>();
        for(NflDataProvider.TeamReference ref : refs) {
            var expected = ALL.stream().filter(t -> t.id().equals(ref.id())).findFirst()
                    .orElseThrow(() -> new ProviderFailure("Unknown ESPN team; review franchise catalog"));
            if(!seen.add(ref.id()) || !expected.accepts(ref.code()))
                throw new ProviderFailure("Duplicate or conflicting ESPN team mapping");
        }
        if(seen.size() != ALL.size()) throw new ProviderFailure("Incomplete NFL franchise catalog");
    }
}
