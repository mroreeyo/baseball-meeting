package com.dugout.baseballmeeting.backend.config.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint,
            JwtAccessDeniedHandler jwtAccessDeniedHandler
    ) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                        .accessDeniedHandler(jwtAccessDeniedHandler)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/health", "/actuator/health", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/kakao/user-info").permitAll()
                        .requestMatchers(HttpMethod.GET, "/home/news-fetch", "/home/ranking", "/home/calendar-games", "/record/**", "/api/win-rates/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/matching-post", "/matching-post/*").permitAll()
                        .requestMatchers("/api/me", "/api/me/**", "/mypage/**", "/api/chat/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/matching-post", "/matching-post/**").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/matching-post/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/matching-post/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/matching-post/**").authenticated()
                        .requestMatchers("/home/entry-banner", "/home/recent-matching-posts").authenticated()
                        .anyRequest().permitAll()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
