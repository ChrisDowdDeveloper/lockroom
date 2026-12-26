package com.lockroom.api.odds.internal.provider;

import com.lockroom.api.config.LockroomProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import org.springframework.http.HttpHeaders;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;


@Component
public class TheOddsApiProvider implements OddsProvider {
    private static final Logger log = LoggerFactory.getLogger(TheOddsApiProvider.class);
    private static final String NFL = "americanfootball_nfl";
    private static final int MAX_BYTES = 2 * 1024 * 1024;

    private final JsonMapper mapper;
    private final RestClient http;

    @Autowired
    public TheOddsApiProvider(LockroomProperties properties, JsonMapper mapper) {
        this(properties.odds(), mapper);
    }

    TheOddsApiProvider(LockroomProperties.Odds settings, JsonMapper mapper) {
        this.mapper = mapper;
        this.http = settings != null && settings.enabled() ? restClient(settings) : null;
        if(http == null) log.info("Odds provider disabled (ODDS_API_KEY not set)");
        else log.info("Odds provider ready for bookmakers {}", settings.bookmakers());
    }

    @Override public boolean enabled() { return http != null; }

    static RestClient restClient(LockroomProperties.Odds settings) {
        URI base = settings.baseUrl();
        boolean loopback = "127.0.0.1".equals(base.getHost()) || "localhost".equals(base.getHost());
        if (base.getHost() == null || base.getRawUserInfo() != null || base.getRawQuery() != null
                || !("https".equals(base.getScheme()) || (loopback && "http".equals(base.getScheme()))))
            throw new IllegalStateException("lockroom.odds.base-url must be an HTTPS origin");

        HttpClient jdk = HttpClient.newBuilder()
                .connectTimeout(settings.connectTimeout())
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
        JdkClientHttpRequestFactory requests = new JdkClientHttpRequestFactory(jdk);
        requests.setReadTimeout(settings.readTimeout());

        return RestClient.builder()
                .baseUrl(base.toString())
                .requestFactory(requests)
                .defaultHeader("x-api-key", settings.apiKey().strip())
                .build();
    }

    @Override
    public OddsProvider.OddsBatch fetchNflOdds(OddsProvider.OddsRequest request) {
        if (http == null)
            throw new OddsProviderException(OddsProviderException.Kind.DISABLED, "Odds ingestion disabled: no API key configured", null, null, null);
        try {
            return http.get()
                    .uri(b -> b.path("/v4/sports/{sport}/odds")
                            .queryParam("markets", String.join(",", request.markets()))
                            .queryParam("bookmakers", String.join(",", request.bookmakers()))
                            .queryParam("oddsFormat", "american")
                            .queryParam("dateFormat", "iso")
                            .build(NFL))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange((req, res) -> handle(res.getStatusCode().value(), res.getHeaders(), res.getBody()));
        } catch (ResourceAccessException ex) {   // timeouts, DNS failure, connection reset
            throw new OddsProviderException(OddsProviderException.Kind.UNAVAILABLE, "Odds provider unreachable", null, null, ex);
        }
    }

    private OddsProvider.OddsBatch handle(int status, HttpHeaders headers, InputStream body) throws IOException {
        OddsProvider.OddsQuota quota = quota(headers);
        byte[] bytes = body.readNBytes(MAX_BYTES + 1);
        if(bytes.length > MAX_BYTES)
            throw new OddsProviderException(OddsProviderException.Kind.MALFORMED_RESPONSE, "Odds resposne too large", status, quota, null);
        if(status != 200) throw classify(status, bytes, quota);
        if(bytes.length == 0)
            throw new OddsProviderException(OddsProviderException.Kind.MALFORMED_RESPONSE, "Empty odds response", status, quota, null);
        return new OddsProvider.OddsBatch(parse(bytes), quota, Instant.now());
    }

    private static OddsProviderException classify(int status, byte[] errorBody, OddsProvider.OddsQuota quota) {
        String text = new String(errorBody, StandardCharsets.UTF_8);
        OddsProviderException.Kind kind;
        if (text.contains("OUT_OF_USAGE_CREDITS") || Integer.valueOf(0).equals(quota.remaining()))
            kind = OddsProviderException.Kind.OUT_OF_CREDITS;                       // 1. credits gone (status not documented)
        else if (status == 429 || text.contains("EXCEEDED_FREQ_LIMIT"))
            kind = OddsProviderException.Kind.THROTTLED;                            // 2. too fast
        else if (status == 401 || status == 403 || text.contains("INVALID_KEY")
                || text.contains("MISSING_KEY") || text.contains("DEACTIVATED_KEY"))
            kind = OddsProviderException.Kind.UNAUTHORIZED;                         // 3. key problems
        else if (status >= 400 && status < 500)
            kind = OddsProviderException.Kind.INVALID_REQUEST;                      // 4. every other 4xx: the catch-all
        else
            kind = OddsProviderException.Kind.UNAVAILABLE;                          // 5. 5xx and anything unexpected
        return new OddsProviderException(kind,  "Odds provider returned HTTP " + status + " (" + kind + ")", status, quota, null);
    }

    private static OddsProvider.OddsQuota quota(HttpHeaders headers) {
        return new OddsProvider.OddsQuota(intHeader(headers, "x-requests-remaining"),
                intHeader(headers, "x-requests-used"), intHeader(headers, "x-requests-last"));
    }

    private static Integer intHeader(HttpHeaders headers, String name) {
        String value = headers.getFirst(name);
        try { return value == null ? null : Integer.valueOf(value.trim()); }
        catch (NumberFormatException ex) { return null; }   // odd value means unknown, never a crash
    }

    private List<OddsProvider.OddsEvent> parse(byte[] body) {
        JsonNode root;
        try { root = mapper.readTree(body); }
        catch (RuntimeException ex) { throw malformed("Invalid odds JSON"); }   // no body in the message
        if (root == null || !root.isArray()) throw malformed("Expected a JSON array of events");

        var events = new ArrayList<OddsProvider.OddsEvent>();
        var seen = new HashSet<String>();
        for (JsonNode e : root) {
            String id = text(e, "id", 64);
            if (!seen.add(id)) throw malformed("Repeated event id");
            if (!NFL.equals(text(e, "sport_key", 64))) throw malformed("Unexpected sport");
            var books = new ArrayList<OddsProvider.Bookmaker>();
            for (JsonNode b : array(e, "bookmakers")) {
                var markets = new ArrayList<OddsProvider.Market>();
                for (JsonNode m : array(b, "markets")) {
                    String key = text(m, "key", 32);
                    var outcomes = new ArrayList<OddsProvider.Outcome>();
                    for (JsonNode o : array(m, "outcomes"))
                        outcomes.add(new OddsProvider.Outcome(text(o, "name", 120), price(o), point(o, !"h2h".equals(key))));
                    markets.add(new OddsProvider.Market(key, optionalInstant(m, "last_update"), List.copyOf(outcomes)));
                }
                books.add(new OddsProvider.Bookmaker(text(b, "key", 40), text(b, "title", 80), List.copyOf(markets)));
            }
            events.add(new OddsProvider.OddsEvent(id, instant(e, "commence_time"),
                    text(e, "home_team", 120), text(e, "away_team", 120), List.copyOf(books)));
        }
        return List.copyOf(events);
    }

    private static int price(JsonNode o) {
        JsonNode n = o.path("price");
        if (!n.isIntegralNumber() || !n.canConvertToInt()) throw malformed("Invalid American price");
        return n.asInt();
    }

    private static BigDecimal point(JsonNode o, boolean required) {
        JsonNode n = o.path("point");
        if (n.isMissingNode() || n.isNull()) {
            if (required) throw malformed("Missing line");
            return null;
        }
        if (!n.isNumber()) throw malformed("Invalid line");
        return n.decimalValue();
    }

    private static Instant optionalInstant(JsonNode node, String field) {
        JsonNode n = node.path(field);
        return n.isMissingNode() || n.isNull() ? null : instant(node, field);
    }

    private static OddsProviderException malformed(String message) {
        return new OddsProviderException(OddsProviderException.Kind.MALFORMED_RESPONSE, message, 200, null, null);
    }

    private static JsonNode array(JsonNode parent, String field) {
        JsonNode value = parent.path(field);
        if (!value.isArray()) throw malformed("Missing expected array: " + field);
        return value;
    }

    private static String text(JsonNode parent, String field, int max) {
        JsonNode value = parent.path(field);
        if (!value.isTextual()) throw malformed("Missing text: " + field);
        String s = value.asText().strip();
        if (s.isEmpty() || s.length() > max || s.codePoints().anyMatch(Character::isISOControl))
            throw malformed("Invalid text: " + field);
        return s;
    }

    private static Instant instant(JsonNode node, String field) {
        try { return OffsetDateTime.parse(text(node, field, 40)).toInstant(); }
        catch (RuntimeException ex) { throw malformed("Invalid kickoff date"); }
    }

    @Override
    public String namespace() { return "the_odds_api"; }
}
