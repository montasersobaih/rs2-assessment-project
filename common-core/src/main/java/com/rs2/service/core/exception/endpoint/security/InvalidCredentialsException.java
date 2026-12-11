package com.rs2.service.core.exception.endpoint.security;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 09-12-2026
 * @since 1.0.0
 */

public final class InvalidCredentialsException extends AuthenticationException {

    public InvalidCredentialsException() {
        super("invalid-credentials");
    }
}