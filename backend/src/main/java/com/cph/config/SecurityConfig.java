package com.cph.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Phase 1 security configuration — permits all requests.
 *
 * <p>Spring Security is on the classpath so that future auth features
 * (JWT, OAuth2) can be wired in without dependency changes. This config
 * disables the default form-login and CSRF (appropriate for a stateless
 * REST API) and opens all endpoints.
 *
 * <p><b>Future upgrade path:</b>
 * <ol>
 *   <li>Add a JWT filter before {@code UsernamePasswordAuthenticationFilter}.</li>
 *   <li>Replace {@code permitAll()} with role-based matchers.</li>
 *   <li>Enable CORS policy for the frontend origin.</li>
 * </ol>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Defines the HTTP security filter chain.
     *
     * @param http the Spring Security DSL builder
     * @return the configured filter chain
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth ->
                    auth.anyRequest().permitAll());

        return http.build();
    }
}
