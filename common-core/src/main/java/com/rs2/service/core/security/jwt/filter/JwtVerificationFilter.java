package com.rs2.service.core.security.jwt.filter;

import com.rs2.service.core.exception.technical.TechnicalException;
import com.rs2.service.core.rest.dto.RestResponse;
import com.rs2.service.core.security.authentication.AccessTokenAuthenticationToken;
import com.rs2.service.core.security.jwt.dto.JwtVerificationResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.converter.FormHttpMessageConverter;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.json.JsonMapper;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 09-12-2026
 * @since 1.0.0
 */

public final class JwtVerificationFilter extends OncePerRequestFilter {

    private final Logger log = LoggerFactory.getLogger(JwtVerificationFilter.class);

    private final JsonMapper mapper;

    private final RestClient restClient;

    public JwtVerificationFilter(JsonMapper mapper, String verificationUrl) {
        this.mapper = mapper;
        this.restClient = RestClient
                .builder()
                .configureMessageConverters(converters -> {
                    converters
                            .registerDefaults()
                            .withJsonConverter(new JacksonJsonHttpMessageConverter(mapper))
                            .addCustomConverter(new FormHttpMessageConverter());
                })
                .baseUrl(Objects.requireNonNull(verificationUrl, "Token verification URL must not be null"))
                .build();
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        var header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (Objects.nonNull(header) && header.startsWith("Bearer")) {
            var token = header.replaceFirst("Bearer\\s*", "");
            RestResponse<?> restResponse;

            try {
                restResponse = restClient.post()
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .body(MultiValueMap.fromSingleValue(Map.of("token", token)))
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .body(RestResponse.class);
            } catch (RuntimeException ex) {
                throw new TechnicalException(ex);
            }

            if (!restResponse.success()) {
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                mapper.writeValue(response.getOutputStream(), restResponse);
                return;
            }

            var body = mapper.convertValue(restResponse.data(), JwtVerificationResponse.class);
            var authentication = AccessTokenAuthenticationToken.authenticated(body);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        try {
            filterChain.doFilter(request, response);
        } catch (RuntimeException ex) {
            throw new TechnicalException(ex);
        }
    }
}