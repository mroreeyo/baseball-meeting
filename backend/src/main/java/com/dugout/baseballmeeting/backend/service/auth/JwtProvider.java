package com.dugout.baseballmeeting.backend.service.auth;

import com.dugout.baseballmeeting.backend.config.security.JwtProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class JwtProvider {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final Base64.Encoder BASE64_URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder BASE64_URL_DECODER = Base64.getUrlDecoder();

    private final JwtProperties properties;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    @Autowired
    public JwtProvider(JwtProperties properties, ObjectMapper objectMapper) {
        this(properties, objectMapper, Clock.systemUTC());
    }

    JwtProvider(JwtProperties properties, ObjectMapper objectMapper, Clock clock) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    public String createAccessToken(AuthClaims claims) {
        return createToken(claims, properties.accessTokenExpirationMs());
    }

    public String createRefreshToken(AuthClaims claims) {
        return createToken(claims, properties.refreshTokenExpirationMs());
    }

    public AuthClaims parseAndValidate(String token) {
        if (token == null || token.isBlank()) {
            throw new JwtAuthenticationException("인증 토큰이 비어 있습니다.");
        }

        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new JwtAuthenticationException("JWT 형식이 올바르지 않습니다.");
        }

        String signingInput = parts[0] + "." + parts[1];
        String expectedSignature = sign(signingInput);
        if (!MessageDigest.isEqual(expectedSignature.getBytes(StandardCharsets.UTF_8), parts[2].getBytes(StandardCharsets.UTF_8))) {
            throw new JwtAuthenticationException("JWT 서명이 유효하지 않습니다.");
        }

        try {
            JsonNode header = objectMapper.readTree(BASE64_URL_DECODER.decode(parts[0]));
            if (!"HS256".equals(header.path("alg").asText()) || !"JWT".equals(header.path("typ").asText())) {
                throw new JwtAuthenticationException("지원하지 않는 JWT 헤더입니다.");
            }

            JsonNode payload = objectMapper.readTree(BASE64_URL_DECODER.decode(parts[1]));
            long expiresAt = payload.path("exp").asLong(0L);
            if (expiresAt <= Instant.now(clock).getEpochSecond()) {
                throw new JwtAuthenticationException("인증 토큰이 만료되었습니다.");
            }

            Long userId = payload.hasNonNull("userId") ? payload.get("userId").asLong() : null;
            String email = firstNonBlank(payload.path("email").asText(null), payload.path("sub").asText(null));
            String nickname = payload.path("nickname").asText(null);
            if (userId == null || email == null || email.isBlank()) {
                throw new JwtAuthenticationException("JWT 필수 claim이 누락되었습니다.");
            }
            return new AuthClaims(userId, email, nickname);
        } catch (JwtAuthenticationException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new JwtAuthenticationException("JWT payload를 읽을 수 없습니다.", ex);
        }
    }

    private String createToken(AuthClaims claims, long expirationMillis) {
        if (claims == null || claims.userId() == null || claims.email() == null || claims.email().isBlank()) {
            throw new JwtAuthenticationException("JWT 생성에 필요한 사용자 claim이 누락되었습니다.");
        }
        long now = Instant.now(clock).getEpochSecond();
        long expiresAt = now + Math.max(1L, expirationMillis / 1000L);

        Map<String, Object> header = new LinkedHashMap<>();
        header.put("alg", "HS256");
        header.put("typ", "JWT");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", claims.email());
        payload.put("userId", claims.userId());
        payload.put("email", claims.email());
        payload.put("nickname", claims.nickname());
        payload.put("iat", now);
        payload.put("exp", expiresAt);

        String signingInput = base64Json(header) + "." + base64Json(payload);
        return signingInput + "." + sign(signingInput);
    }

    private String base64Json(Map<String, Object> value) {
        try {
            return BASE64_URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(value));
        } catch (JsonProcessingException ex) {
            throw new JwtAuthenticationException("JWT JSON 직렬화에 실패했습니다.", ex);
        }
    }

    private String sign(String signingInput) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(resolveSecret().getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            return BASE64_URL_ENCODER.encodeToString(mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new JwtAuthenticationException("JWT 서명에 실패했습니다.", ex);
        }
    }

    private String resolveSecret() {
        if (properties.secret() == null || properties.secret().isBlank()) {
            throw new JwtAuthenticationException("JWT_SECRET 환경변수가 설정되지 않았습니다.");
        }
        return properties.secret();
    }

    private String firstNonBlank(String first, String second) {
        if (first != null && !first.isBlank()) {
            return first;
        }
        return second;
    }
}
