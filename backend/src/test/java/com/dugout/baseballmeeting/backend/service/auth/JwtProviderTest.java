package com.dugout.baseballmeeting.backend.service.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dugout.baseballmeeting.backend.config.security.JwtProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class JwtProviderTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-06-05T00:00:00Z"), ZoneOffset.UTC);
    private static final JwtProperties PROPERTIES = new JwtProperties(
            "test-secret-for-jwt-provider-32-bytes-minimum",
            3_600_000,
            1_209_600_000
    );

    private final JwtProvider jwtProvider = new JwtProvider(PROPERTIES, new ObjectMapper(), FIXED_CLOCK);

    @Test
    void createsAndValidatesAccessTokenClaims() {
        String token = jwtProvider.createAccessToken(new AuthClaims(1L, "user@example.com", "야구팬"));

        AuthClaims claims = jwtProvider.parseAndValidate(token);

        assertThat(claims.userId()).isEqualTo(1L);
        assertThat(claims.email()).isEqualTo("user@example.com");
        assertThat(claims.nickname()).isEqualTo("야구팬");
    }

    @Test
    void rejectsTamperedToken() {
        String token = jwtProvider.createAccessToken(new AuthClaims(1L, "user@example.com", "야구팬"));
        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertThatThrownBy(() -> jwtProvider.parseAndValidate(tampered))
                .isInstanceOf(JwtAuthenticationException.class)
                .hasMessageContaining("서명");
    }

    @Test
    void rejectsExpiredToken() {
        JwtProvider expiredProvider = new JwtProvider(
                new JwtProperties("test-secret-for-jwt-provider-32-bytes-minimum", 1, 1),
                new ObjectMapper(),
                FIXED_CLOCK
        );
        String token = expiredProvider.createAccessToken(new AuthClaims(1L, "user@example.com", "야구팬"));
        JwtProvider laterProvider = new JwtProvider(
                new JwtProperties("test-secret-for-jwt-provider-32-bytes-minimum", 1, 1),
                new ObjectMapper(),
                Clock.fixed(Instant.parse("2026-06-05T00:00:02Z"), ZoneOffset.UTC)
        );

        assertThatThrownBy(() -> laterProvider.parseAndValidate(token))
                .isInstanceOf(JwtAuthenticationException.class)
                .hasMessageContaining("만료");
    }
}
