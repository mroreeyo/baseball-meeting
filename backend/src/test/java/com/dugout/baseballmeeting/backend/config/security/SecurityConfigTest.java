package com.dugout.baseballmeeting.backend.config.security;

import static org.hamcrest.Matchers.equalTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dugout.baseballmeeting.backend.service.auth.AuthClaims;
import com.dugout.baseballmeeting.backend.service.auth.JwtProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtProvider jwtProvider;

    @Test
    void permitsHealthWithoutToken() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", equalTo("UP")));
    }

    @Test
    void rejectsProtectedEndpointWithoutTokenAs401Json() throws Exception {
        mockMvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", equalTo(401)))
                .andExpect(jsonPath("$.code", equalTo("AUTH_INVALID_TOKEN")))
                .andExpect(jsonPath("$.path", equalTo("/api/me")));
    }

    @Test
    void resolvesPrincipalFromBearerToken() throws Exception {
        String token = jwtProvider.createAccessToken(new AuthClaims(7L, "user@example.com", "야구팬"));

        mockMvc.perform(get("/api/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", equalTo(7)))
                .andExpect(jsonPath("$.email", equalTo("user@example.com")))
                .andExpect(jsonPath("$.nickname", equalTo("야구팬")));
    }

    @Test
    void rejectsInvalidBearerTokenAs401Json() throws Exception {
        mockMvc.perform(get("/api/me").header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code", equalTo("AUTH_INVALID_TOKEN")));
    }

    @Test
    void requiresTokenForMatchingWrites() throws Exception {
        mockMvc.perform(post("/matching-post").contentType("application/json").content("{\"title\":\"제목\",\"content\":\"본문\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code", equalTo("AUTH_INVALID_TOKEN")));
    }
}
