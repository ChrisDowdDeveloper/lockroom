package com.lockroom.api.config;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.ECDSASigner;
import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.ECKey;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.KeyPairGenerator;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.security.spec.ECGenParameterSpec;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtException;
import static org.junit.jupiter.api.Assertions.*;

class SecurityConfigurationTests {
    @Test
    void onlyMatchingHttpsProviderUrlsAreAccepted() {
        String issuer = "https://lockroom-test.supabase.co/auth/v1";
        assertDoesNotThrow(() -> SecurityConfiguration.validateProvider(issuer,
                issuer + "/.well-known/jwks.json"));
        assertThrows(IllegalStateException.class, () ->
                SecurityConfiguration.validateProvider(issuer,
                        "https://other.supabase.co/auth/v1/.well-known/jwks.json"));
        assertThrows(IllegalStateException.class, () ->
                SecurityConfiguration.validateProvider("http://lockroom-test.supabase.co/auth/v1",
                        "http://lockroom-test.supabase.co/auth/v1/.well-known/jwks.json"));
        assertThrows(IllegalStateException.class, () -> SecurityConfiguration.validateProvider("", ""));
    }

    @Test
    void missingConfigurationFailsClosedInDevelopmentAndFailsStartupInProduction() {
        var cfg = new SecurityConfiguration();
        var props = new LockroomProperties(null, new LockroomProperties.Supabase("", ""),
                null, null, null, null);
        var dev = new MockEnvironment();
        dev.setActiveProfiles("development");
        var decoder = cfg.jwtDecoder(props, dev);
        assertThrows(BadJwtException.class, () -> decoder.decode("anything"));
        var prod = new MockEnvironment();
        prod.setActiveProfiles("production");
        assertThrows(IllegalStateException.class, () -> cfg.jwtDecoder(props, prod));
    }

    @Test
    void jwksDecoderFetchesPublicEcKeyAndVerifiesEs256() throws Exception {
        String issuer = "https://lockroom-test.supabase.co/auth/v1";
        String subject = UUID.randomUUID().toString();
        var generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(new ECGenParameterSpec("secp256r1"));
        var pair = generator.generateKeyPair();
        var other = generator.generateKeyPair();
        var jwk = new ECKey.Builder(Curve.P_256, (ECPublicKey) pair.getPublic())
                .keyID("auth-test-key").algorithm(JWSAlgorithm.ES256).build();
        byte[] json = new JWKSet(jwk).toString().getBytes(StandardCharsets.UTF_8);
        var requests = new AtomicInteger();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/jwks", exchange -> {
            requests.incrementAndGet();
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, json.length);
            try (var body = exchange.getResponseBody()) { body.write(json); }
            finally { exchange.close(); }
        });
        server.start();
        try {
            String localJwks = "http://127.0.0.1:" + server.getAddress().getPort() + "/jwks";
            var decoder = SecurityConfiguration.decoderFor(issuer, localJwks);
            assertEquals(subject, decoder.decode(ecToken(issuer, subject, (ECPrivateKey) pair.getPrivate())).getSubject());
            assertTrue(requests.get() >= 1);
            assertThrows(JwtException.class, () ->
                    decoder.decode(ecToken(issuer, subject, (ECPrivateKey) other.getPrivate())));
        } finally {
            server.stop(0);
        }
    }

    private static String ecToken(String issuer, String subject, ECPrivateKey key) throws Exception {
        var claims = new JWTClaimsSet.Builder().issuer(issuer).subject(subject)
                .audience("authenticated").issueTime(Date.from(Instant.now()))
                .expirationTime(Date.from(Instant.now().plusSeconds(300)))
                .claim("role", "authenticated").claim("is_anonymous", false).build();
        var jwt = new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.ES256)
                .keyID("auth-test-key").build(), claims);
        jwt.sign(new ECDSASigner(key));
        return jwt.serialize();
    }
}
