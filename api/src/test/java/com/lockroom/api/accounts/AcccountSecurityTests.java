package com.lockroom.api.accounts;

import com.jayway.jsonpath.JsonPath;
import com.lockroom.api.config.SupabaseJwtValidators;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.hamcrest.Matchers;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "lockroom.supabase.issuer=",
        "lockroom.supabase.jwks-url=",
        "lockroom.security.allowed-origins=http://localhost:5173"
})
@ActiveProfiles("test")
@Testcontainers
@Import(AccountSecurityTests.TestKeys.class)
class AccountSecurityTests {
    private static final String ISSUER = "https://test-project.supabase.co/auth/v1";
    private static final String SYNC = "/api/accounts/sync";
    private static final String ME = "/api/accounts/me";
    private static final KeyPair KEY = rsaKey();
    private static final KeyPair OTHER_KEY = rsaKey();

    @Container @ServiceConnection
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:17-alpine").withDatabaseName("lockroom_auth_test");

    @Autowired WebApplicationContext context;
    @Autowired JdbcTemplate jdbc;
    @Autowired AccountDirectory accounts;
    private MockMvc mvc;

    @BeforeEach
    void configureMockMvc() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class TestKeys {
        @Bean @Primary
        JwtDecoder testJwtDecoder() {
            // Real RSA signature verification with ephemeral test keys, same claim validators.
            // The live hosted JWKS discovery is a separate acceptance check.
            NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey((RSAPublicKey) KEY.getPublic()).build();
            decoder.setJwtValidator(SupabaseJwtValidators.forIssuer(ISSUER));
            return decoder;
        }
    }

    @Test
    void healthIsPublicAndAccountRoutesRequireBearer() throws Exception {
        mvc.perform(get("/health")).andExpect(status().isOk());
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mvc.perform(get(ME)).andExpect(status().isUnauthorized());
        mvc.perform(post(SYNC)).andExpect(status().isUnauthorized());
        mvc.perform(put(ME).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get(ME).header(HttpHeaders.AUTHORIZATION, "Bearer malformed"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidSignatureIssuerAudienceExpirySubjectAndRolesAreRejected() throws Exception {
        String id = UUID.randomUUID().toString();
        Instant expiry = Instant.now().plusSeconds(600);
        String[] invalid = {
                signed(OTHER_KEY, ISSUER, "authenticated", id, "authenticated", false, expiry, "a@example.test"),
                signed(KEY, "https://wrong.supabase.co/auth/v1", "authenticated", id, "authenticated", false, expiry, "a@example.test"),
                signed(KEY, ISSUER, "wrong", id, "authenticated", false, expiry, "a@example.test"),
                signed(KEY, ISSUER, "authenticated", id, "authenticated", false, Instant.now().minusSeconds(600), "a@example.test"),
                signed(KEY, ISSUER, "authenticated", id, "authenticated", false, null, "a@example.test"),
                signed(KEY, ISSUER, "authenticated", "not-a-uuid", "authenticated", false, expiry, "a@example.test"),
                signed(KEY, ISSUER, "authenticated", id, "service_role", false, expiry, "a@example.test"),
                signed(KEY, ISSUER, "authenticated", id, "anon", false, expiry, "a@example.test"),
                signed(KEY, ISSUER, "authenticated", id, "authenticated", true, expiry, "a@example.test")
        };
        for (String token : invalid) {
            mvc.perform(post(SYNC).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                    .andExpect(status().isUnauthorized());
        }
        assertEquals(0, jdbc.queryForObject(
                "SELECT count(*) FROM app_user WHERE auth_subject = ?", Integer.class, id));
    }

    @Test
    void synchronizationIsIdempotentAndEmailComesFromVerifiedToken() throws Exception {
        String subject = UUID.randomUUID().toString();
        String token = valid(subject, "one@example.test");
        mvc.perform(get(ME).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isForbidden());
        String id = sync(token);
        assertEquals(id, sync(token));
        mvc.perform(post(SYNC).header(HttpHeaders.AUTHORIZATION, bearer(valid(subject, "two@example.test")))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"forged@example.test\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.email").value("two@example.test"));
        assertEquals(1, jdbc.queryForObject(
                "SELECT count(*) FROM app_user WHERE auth_issuer = ? AND auth_subject = ?",
                Integer.class, ISSUER, subject));

        // Fixture: a deletion that satisfies ck_app_user_deleted_anonymized.
        // Real account deletion and identity revocation are future features (ADR 0001).
        UUID userId = UUID.fromString(id);
        jdbc.update("""
            UPDATE app_user
               SET status = 'DELETED', deleted_at = now(), email = NULL, avatar_url = NULL,
                   auth_subject = 'deleted:' || id::text,
                   username = 'deleted:' || id::text,
                   display_name = 'Deleted User'
             WHERE id = ?
            """, userId);

        // The old token can no longer read or edit the scrubbed account.
        mvc.perform(get(ME).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isForbidden());
        mvc.perform(put(ME).header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content(profile("member_test", "Member", null)))
                .andExpect(status().isForbidden());

        // Other modules looking up the deleted account by ID are refused.
        ResponseStatusException refused =
                assertThrows(ResponseStatusException.class, () -> accounts.requireActiveUser(userId));
        assertEquals(403, refused.getStatusCode().value());

        // Current behavior: syncing again creates a brand-new account; the deleted one is never revived.
        // Blocking re-registration belongs to the future deletion feature (ADR 0001).
        mvc.perform(post(SYNC).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(Matchers.not(id)));
        assertEquals("DELETED", jdbc.queryForObject(
                "SELECT status FROM app_user WHERE id = ?", String.class, userId));
    }

    @Test
    void concurrentFirstSyncCreatesOneMember() throws Exception {
        String subject = UUID.randomUUID().toString();
        String token = valid(subject, "race@example.test");
        try (var executor = Executors.newFixedThreadPool(2)) {
            var a = executor.submit(() -> sync(token));
            var b = executor.submit(() -> sync(token));
            assertEquals(a.get(20, TimeUnit.SECONDS), b.get(20, TimeUnit.SECONDS));
        }
        assertEquals(1, jdbc.queryForObject(
                "SELECT count(*) FROM app_user WHERE auth_issuer = ? AND auth_subject = ?",
                Integer.class, ISSUER, subject));
    }

    @Test
    void profilesAreSelfScopedAndUpdatesEnforceValidationAndUniqueness() throws Exception {
        String one = valid(UUID.randomUUID().toString(), "one@example.test");
        String two = valid(UUID.randomUUID().toString(), "two@example.test");
        String oneId = sync(one);
        String twoId = sync(two);
        assertNotEquals(oneId, twoId);
        String handle = "u_" + UUID.randomUUID().toString().substring(0, 8);
        mvc.perform(put(ME).header(HttpHeaders.AUTHORIZATION, bearer(one))
                        .contentType(MediaType.APPLICATION_JSON).content(profile(handle, "Lockroom Member", "https://example.test/avatar.png")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(oneId))
                .andExpect(jsonPath("$.username").value(handle))
                .andExpect(jsonPath("$.email").value("one@example.test"))
                .andExpect(jsonPath("$.authSubject").doesNotExist());
        mvc.perform(put(ME).header(HttpHeaders.AUTHORIZATION, bearer(two))
                        .contentType(MediaType.APPLICATION_JSON).content(profile(handle.toUpperCase(java.util.Locale.ROOT), "Another", null)))
                .andExpect(status().isConflict());
        mvc.perform(put(ME).header(HttpHeaders.AUTHORIZATION, bearer(one))
                        .contentType(MediaType.APPLICATION_JSON).content(profile("bad space", "Member", null)))
                .andExpect(status().isBadRequest());
        mvc.perform(put(ME).header(HttpHeaders.AUTHORIZATION, bearer(one))
                        .contentType(MediaType.APPLICATION_JSON).content(profile(handle, "Member", "javascript:alert(1)")))
                .andExpect(status().isBadRequest());
        mvc.perform(put(ME).header(HttpHeaders.AUTHORIZATION, bearer(one))
                        .contentType(MediaType.APPLICATION_JSON).content(profile(handle, "Updated", null)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.displayName").value("Updated"))
                .andExpect(jsonPath("$.avatarUrl").doesNotExist());
        mvc.perform(get(ME).header(HttpHeaders.AUTHORIZATION, bearer(two)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(twoId))
                .andExpect(jsonPath("$.displayName").value("Member"));
        mvc.perform(get("/api/accounts/" + twoId).header(HttpHeaders.AUTHORIZATION, bearer(one)))
                .andExpect(status().isForbidden());
        mvc.perform(post(SYNC).header(HttpHeaders.AUTHORIZATION, bearer(one)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.displayName").value("Updated"))
                .andExpect(jsonPath("$.username").value(handle));
    }

    @Test
    void corsAllowsOnlyConfiguredOriginAndOtherPathsAreDenied() throws Exception {
        mvc.perform(options(ME).header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "PUT")
                        .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
        mvc.perform(options(ME).header("Origin", "https://evil.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/jobs/run").header(HttpHeaders.AUTHORIZATION,
                        bearer(valid(UUID.randomUUID().toString(), "job@example.test"))))
                .andExpect(status().isForbidden());
    }

    private String sync(String token) throws Exception {
        String body = mvc.perform(post(SYNC).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private static String profile(String username, String displayName, String avatar) {
        return "{\"username\":\"" + username + "\",\"displayName\":\"" + displayName +
                "\",\"avatarUrl\":" + (avatar == null ? "null" : "\"" + avatar + "\"") + "}";
    }

    private static String bearer(String token) { return "Bearer " + token; }

    private static String valid(String subject, String email) throws Exception {
        return signed(KEY, ISSUER, "authenticated", subject, "authenticated", false,
                Instant.now().plusSeconds(600), email);
    }

    private static String signed(KeyPair pair, String issuer, String audience, String subject,
                                 String role, boolean anonymous, Instant expiry, String email) throws Exception {
        var claims = new JWTClaimsSet.Builder().issuer(issuer).audience(audience)
                .subject(subject).issueTime(Date.from(Instant.now().minusSeconds(1200)))
                .claim("role", role).claim("is_anonymous", anonymous).claim("email", email);
        if (expiry != null) claims.expirationTime(Date.from(expiry));
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims.build());
        jwt.sign(new RSASSASigner(pair.getPrivate()));
        return jwt.serialize();
    }

    private static KeyPair rsaKey() {
        try {
            var generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }
}
