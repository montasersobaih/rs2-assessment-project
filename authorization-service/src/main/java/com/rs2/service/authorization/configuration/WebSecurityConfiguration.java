package com.rs2.service.authorization.configuration;

import com.rs2.service.authorization.configuration.properties.JwtProperties;
import com.rs2.service.authorization.service.UserDetailsService;
import com.rs2.service.core.security.jwt.filter.JwtVerificationFilter;
import io.jsonwebtoken.security.Keys;
import java.util.Base64;
import javax.crypto.SecretKey;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.CorsConfigurer;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.annotation.web.configurers.FormLoginConfigurer;
import org.springframework.security.config.annotation.web.configurers.HttpBasicConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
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
@EnableConfigurationProperties(JwtProperties.class)
class WebSecurityConfiguration {

    @Bean
    SecretKey jwtSigningKey(JwtProperties jwtProperties) {
        return Keys.hmacShaKeyFor(Base64.getDecoder().decode(jwtProperties.secret()));
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationProvider authenticationProvider(PasswordEncoder encoder, UserDetailsService service) {
        return new DaoAuthenticationProvider(service) {{
            setPasswordEncoder(encoder);
        }};
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) {
        return configuration.getAuthenticationManager();
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http, AuthenticationProvider aProvider, JsonMapper mapper, JwtProperties jwtProperties) {
        return http
                .csrf(CsrfConfigurer::disable)
                .cors(CorsConfigurer::disable)
                .formLogin(FormLoginConfigurer::disable)
                .httpBasic(HttpBasicConfigurer::disable)
                .authenticationProvider(aProvider)
                .sessionManagement(configurer -> configurer.sessionCreationPolicy(STATELESS))
                .addFilterBefore(
                        new JwtVerificationFilter(mapper, jwtProperties.tokenVerifyUrl()),
                        UsernamePasswordAuthenticationFilter.class
                )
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
                            "/webjars/**",
                            "/v*/users/**",
                            "/v*/token/**"
                    ).permitAll();
                    request.anyRequest().authenticated();
                })
                .build();
    }
}
