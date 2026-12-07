package com.rs2.service.authorization.configuration;

import com.rs2.service.authorization.configuration.properties.JwtProperties;
import com.rs2.service.authorization.context.JwtContextHolder;
import com.rs2.service.authorization.service.UserDetailsService;
import jakarta.annotation.PostConstruct;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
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
import org.springframework.validation.annotation.Validated;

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
            HttpSecurity http, AuthenticationProvider aProvider, UserDetailsService uService) {
        return http
                .csrf(CsrfConfigurer::disable)
                .cors(CorsConfigurer::disable)
                .formLogin(FormLoginConfigurer::disable)
                .httpBasic(HttpBasicConfigurer::disable)
                .authenticationProvider(aProvider)
                .sessionManagement(configurer -> configurer.sessionCreationPolicy(STATELESS))
                // .addFilterBefore(new JWTExtractorFilter(uService), UsernamePasswordAuthenticationFilter.class)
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

    @Autowired
    void loadJWTProperties(JwtProperties properties) {
        JwtContextHolder.setProperties(properties);
    }
}
