package com.rs2.service.core.security.jwt.dto;

import java.util.Set;
import java.util.UUID;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 10-12-2026
 * @since 1.0.0
 */

public class JwtVerificationResponse {

    private UUID id;

    private String username;

    private Set<String> authorities;

    public JwtVerificationResponse() {}

    public JwtVerificationResponse(UUID id, String username, Set<String> authorities) {
        this.id = id;
        this.username = username;
        this.authorities = authorities;
    }

    public UUID getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public Set<String> getAuthorities() {
        return authorities;
    }
}
