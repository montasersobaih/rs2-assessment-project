package com.rs2.service.transactionledger.configuration;

import com.rs2.service.transactionledger.filter.JwtVerificationFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.CorsConfigurer;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.annotation.web.configurers.FormLoginConfigurer;
import org.springframework.security.config.annotation.web.configurers.HttpBasicConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 03-12-2026
 * @since 1.0.0
 */

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(jsr250Enabled = true)
class WebSecurityConfiguration {

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http, JwtVerificationFilter jwtVerificationFilter) {
        return http
                .csrf(CsrfConfigurer::disable)
                .cors(CorsConfigurer::disable)
                .formLogin(FormLoginConfigurer::disable)
                .httpBasic(HttpBasicConfigurer::disable)
                .sessionManagement(configurer -> configurer.sessionCreationPolicy(STATELESS))
                .addFilterBefore(jwtVerificationFilter, UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(request -> {
                    request.requestMatchers(
                            "/swagger-ui.html",
                            "/swagger-ui/**",
                            "/swagger-resources/**",
                            "/v*/api-docs",
                            "/v*/api-docs/**",
                            "/api-docs/**",
                            "/configuration/ui",
                            "/configuration/security",
                            "/webjars/**"
                    ).permitAll();
                    request.anyRequest().authenticated();
                })
                .build();
    }

    @Bean
    JwtVerificationFilter jwtVerificationFilter(
            RestClient.Builder builder,
            JsonMapper jsonMapper,
            @Value("${spring.security.jwt.token-verify-url}") String url) {
        return new JwtVerificationFilter(builder.baseUrl(url).build(), jsonMapper);
    }
}
