package com.probestack.forgestudio.design.config.security;

import com.probestack.forgestudio.design.security.jwt.JwtAuthenticationFilter;
import com.probestack.forgestudio.design.security.jwt.JwtTokenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration for generated JWT bearer-token protection.
 *
 * <p>The servlet filter performs token issuing, validation diagnostics, and API
 * protection. Spring Security is configured as stateless and permissive here so
 * the generated JWT filter can return simple JSON responses for scaffolded APIs.</p>
 */
@Configuration
@EnableConfigurationProperties(JwtSecurityProperties.class)
public class SecurityConfig {

    /**
     * Keeps Spring Security stateless and disables browser-oriented defaults.
     */
    @Bean
    public SecurityFilterChain jwtSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll())
                .build();
    }

    /**
     * Creates the generated JWT filter with its service dependencies.
     */
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(
            JwtSecurityProperties properties,
            JwtTokenService tokenService,
            ObjectMapper objectMapper
    ) {
        return new JwtAuthenticationFilter(properties, tokenService, objectMapper);
    }

    /**
     * Registers the generated JWT filter before normal application filters.
     */
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtAuthenticationFilterRegistration(
            JwtAuthenticationFilter filter
    ) {
        FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 20);
        return registration;
    }
}
