package com.rs2.service.core.exception.endpoint.security;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 10-12-2026
 * @since 1.0.0
 */

public class AuthenticationException extends SecurityException {

    public AuthenticationException(String message, Object... values) {
        super("authentication." + message, values);
    }
}
