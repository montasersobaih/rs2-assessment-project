package com.rs2.service.authorization.filter;

import com.rs2.service.authorization.context.JwtContextHolder;
import com.rs2.service.authorization.model.dto.token.response.VerifyAccessTokenResponse;
import com.rs2.service.core.rest.dto.RestResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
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

    public JwtVerificationFilter(RestClient.Builder builder, JsonMapper mapper) {
        this.restClient = builder.baseUrl(JwtContextHolder.getTokenVerifyUrl()).build();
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

            var data = mapper.convertValue(restResponse.data(), VerifyAccessTokenResponse.class);
            var authentication = new UsernamePasswordAuthenticationToken(
                    data.getId(),
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_".concat(data.getRole().name()))));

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