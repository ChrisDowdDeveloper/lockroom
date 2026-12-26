package com.lockroom.api.odds.internal.provider;

import com.lockroom.api.config.LockroomProperties;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class TheOddsApiProvider implements OddsProvider {
    private static final Logger log = LoggerFactory.getLogger(TheOddsApiProvider.class);
    private static final int MAX_BYTES = 2 * 1024 * 1024;

    private final OddsPayloadReader reader = new OddsPayloadReader();
    private final RestClient http;   // null when no key is configured: nothing to call with

    @Autowired
    public TheOddsApiProvider(LockroomProperties properties) {
        this(properties.odds());
    }

    TheOddsApiProvider(LockroomProperties.Odds settings) {   // tests call this one
        this.http = settings != null && settings.enabled() ? restClient(settings) : null;
        if (http == null) log.info("Odds provider disabled (ODDS_API_KEY not set)");
        else log.info("Odds provider ready for bookmakers {}", settings.bookmakers());
    }

    @Override public String namespace() { return "the_odds_api"; }

    @Override public boolean enabled() { return http != null; }

    @Override
    public OddsBatch fetchNflOdds(OddsRequest request) {
        if (http == null)
            throw new OddsProviderException(OddsProviderException.Kind.DISABLED, "Odds ingestion disabled: no API key configured", null, null, null);
        try {
            return http.get()
                    .uri(b -> b.path("/v4/sports/{sport}/odds")
                            .queryParam("markets", String.join(",", request.markets()))
                            .queryParam("bookmakers", String.join(",", request.bookmakers()))
                            .queryParam("oddsFormat", "american")
                            .queryParam("dateFormat", "iso")
                            .build(OddsPayloadReader.NFL))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange((req, res) -> handle(res.getStatusCode().value(), res.getHeaders(), res.getBody()));
        } catch (ResourceAccessException ex) {   // timeouts, DNS failure, connection reset
            throw new OddsProviderException(OddsProviderException.Kind.UNAVAILABLE, "Odds provider unreachable", null, null, ex);
        }
    }

    private OddsBatch handle(int status, HttpHeaders headers, InputStream body) throws IOException {
        OddsQuota quota = quota(headers);
        byte[] bytes = body.readNBytes(MAX_BYTES + 1);
        if (bytes.length > MAX_BYTES)
            throw new OddsProviderException(OddsProviderException.Kind.MALFORMED_RESPONSE, "Odds response too large", status, quota, null);
        if (status != 200) throw classify(status, bytes, quota);
        if (bytes.length == 0)
            throw new OddsProviderException(OddsProviderException.Kind.MALFORMED_RESPONSE, "Empty odds response", status, quota, null);
        OddsPayloadReader.Result result = reader.read(bytes);
        return new OddsBatch(result.events(), quota, Instant.now(), result.skippedMarkets());
    }

    // Order matters: first match wins. Out-of-credits first because its status code isn't documented.
    private static OddsProviderException classify(int status, byte[] errorBody, OddsQuota quota) {
        String text = new String(errorBody, StandardCharsets.UTF_8);   // stays in memory, never logged
        OddsProviderException.Kind kind;
        if (text.contains("OUT_OF_USAGE_CREDITS") || Integer.valueOf(0).equals(quota.remaining()))
            kind = OddsProviderException.Kind.OUT_OF_CREDITS;
        else if (status == 429 || text.contains("EXCEEDED_FREQ_LIMIT"))
            kind = OddsProviderException.Kind.THROTTLED;
        else if (status == 401 || status == 403 || text.contains("INVALID_KEY")
                || text.contains("MISSING_KEY") || text.contains("DEACTIVATED_KEY"))
            kind = OddsProviderException.Kind.UNAUTHORIZED;
        else if (status >= 400 && status < 500)
            kind = OddsProviderException.Kind.INVALID_REQUEST;
        else
            kind = OddsProviderException.Kind.UNAVAILABLE;   // 5xx, or a redirect we refused to follow
        return new OddsProviderException(kind, "Odds provider returned HTTP " + status + " (" + kind + ")", status, quota, null);
    }

    private static OddsQuota quota(HttpHeaders headers) {
        return new OddsQuota(intHeader(headers, "x-requests-remaining"),
                intHeader(headers, "x-requests-used"), intHeader(headers, "x-requests-last"));
    }

    private static Integer intHeader(HttpHeaders headers, String name) {
        String value = headers.getFirst(name);
        try {
            return value == null ? null : Integer.valueOf(value.trim());
        } catch (NumberFormatException ex) {
            return null;   // odd value means unknown, never a crash
        }
    }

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
}
