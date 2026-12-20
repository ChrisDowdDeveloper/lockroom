package com.lockroom.api.config;

import jakarta.servlet.DispatcherType;
import java.net.URI;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration(proxyBeanMethods = false)
public class SecurityConfiguration {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(Customizer.withDefaults())
                // Only bearer tokens in Authorization headers; never cookie/session auth.
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .requestCache(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(r -> r
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/health", "/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/accounts/sync").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/accounts/me").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/accounts/me").authenticated()
                        .anyRequest().denyAll())
                .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()))
                .build();
    }

    @Bean
    JwtDecoder jwtDecoder(LockroomProperties properties, Environment environment) {
        var supabase = properties.supabase();
        String issuer = supabase == null ? "" : Objects.toString(supabase.issuer(), "").trim();
        String jwks = supabase == null ? "" : Objects.toString(supabase.jwksUrl(), "").trim();

        // CI and unconfigured local development can still boot for health/migration tests.
        // There is no mock login or permissive decoder: every bearer token is rejected.
        boolean local = environment.acceptsProfiles(Profiles.of("development", "test"))
                && !environment.acceptsProfiles(Profiles.of("production", "prod"));
        if (issuer.isEmpty() && jwks.isEmpty() && local) {
            return token -> { throw new BadJwtException("Authentication is not configured"); };
        }
        validateProvider(issuer, jwks);
        return decoderFor(issuer, jwks);
    }

    // Separate builder permits a loopback JWKS fixture in tests; the bean validates HTTPS first.
    static JwtDecoder decoderFor(String issuer, String jwks) {
        SimpleClientHttpRequestFactory requests = new SimpleClientHttpRequestFactory();
        requests.setConnectTimeout(Duration.ofSeconds(5));
        requests.setReadTimeout(Duration.ofSeconds(5));
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwks)
                .jwsAlgorithms(algs -> {
                    algs.clear();
                    algs.add(SignatureAlgorithm.ES256);
                    algs.add(SignatureAlgorithm.RS256);
                })
                .restOperations(new RestTemplate(requests))
                .build();
        decoder.setJwtValidator(SupabaseJwtValidators.forIssuer(issuer));
        return decoder;
    }

    static void validateProvider(String issuer, String jwks) {
        URI uri = URI.create(issuer);
        if (!"https".equals(uri.getScheme()) || uri.getHost() == null ||
                uri.getRawUserInfo() != null || uri.getRawQuery() != null ||
                uri.getRawFragment() != null || !"/auth/v1".equals(uri.getRawPath()) ||
                !jwks.equals(issuer + "/.well-known/jwks.json")) {
            throw new IllegalStateException(
                    "Configure a matching HTTPS Supabase issuer and JWKS URL");
        }
    }

    @Bean
    UrlBasedCorsConfigurationSource corsConfigurationSource(
            @Value("${lockroom.security.allowed-origins}") String rawOrigins,
            Environment environment) {
        boolean local = environment.acceptsProfiles(Profiles.of("development", "test"))
                && !environment.acceptsProfiles(Profiles.of("production", "prod"));
        List<String> origins = Arrays.stream(rawOrigins.split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).distinct().toList();
        if (origins.isEmpty()) throw new IllegalStateException("Configure allowed web origins");
        for (String origin : origins) {
            URI uri = URI.create(origin);
            boolean loopback = "localhost".equals(uri.getHost()) || "127.0.0.1".equals(uri.getHost());
            if (uri.getHost() == null || uri.getRawUserInfo() != null ||
                    uri.getRawQuery() != null || uri.getRawFragment() != null ||
                    !uri.getRawPath().isEmpty() ||
                    !("https".equals(uri.getScheme()) ||
                            (local && loopback && "http".equals(uri.getScheme())))) {
                throw new IllegalStateException("Invalid allowed web origin");
            }
        }
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(origins);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        cors.setAllowCredentials(false);
        cors.setMaxAge(600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", cors);
        return source;
    }
}
