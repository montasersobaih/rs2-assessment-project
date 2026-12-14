package com.rs2.service.authorization.configuration.properties;

import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

@Validated
@ConfigurationProperties("spring.security.jwt")
public record JwtProperties(
        @NotNull String secret,
        @NotNull Duration accessTokenValidity,
        @NotNull Duration refreshTokenValidity,
        @NotNull String tokenVerifyUrl
) {}
