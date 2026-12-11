package com.rs2.service.core.exception.endpoint.security;

import com.rs2.service.core.exception.endpoint.EndpointException;
import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 09-12-2026
 * @since 1.0.0
 */

public class SecurityException extends EndpointException {

    public SecurityException(String message, Object... values) {
        this(message, HttpStatus.UNAUTHORIZED, values);
    }

    public SecurityException(String message, HttpStatus httpStatus, Object... values) {
        super("security." + message, httpStatus, values);
    }
}
