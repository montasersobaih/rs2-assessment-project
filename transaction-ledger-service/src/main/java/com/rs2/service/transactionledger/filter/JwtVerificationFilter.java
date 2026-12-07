package com.rs2.service.transactionledger.filter;

import com.rs2.service.core.rest.dto.RestResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.json.JsonMapper;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 03-12-2026
 * @since 1.0.0
 */

public final class JwtVerificationFilter extends OncePerRequestFilter {

    private final RestClient restClient;

    private final JsonMapper mapper;

    public JwtVerificationFilter(RestClient restClient, JsonMapper mapper) {
        this.restClient = restClient;
        this.mapper = mapper;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        var header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (Objects.nonNull(header) && header.startsWith("Bearer")) {
            var token = header.replaceFirst("Bearer\\s*", "");

            var restResponse = restClient.post()
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(new LinkedMultiValueMap<>() {{
                        add("access_token", token);
                    }})
                    .retrieve()
                    .body(RestResponse.class);

            if (!restResponse.success()) {
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                mapper.writeValue(response.getOutputStream(), restResponse);
                return;
            }

            var data = ((Map<String, Object>) restResponse.data());
            var authentication = new UsernamePasswordAuthenticationToken(
                    UUID.fromString(data.get("id").toString()),
                    null,
                    Optional.of("role")
                            .map(data::get)
                            .map(Object::toString)
                            .map("ROLE_"::concat)
                            .map(SimpleGrantedAuthority::new)
                            .stream().toList()
            );

            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        try {
            filterChain.doFilter(request, response);
        } catch (RuntimeException ex) {
            System.out.println("Error caught");
        }
    }
}