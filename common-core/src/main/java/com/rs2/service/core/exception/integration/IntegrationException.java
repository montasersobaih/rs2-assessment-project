package com.rs2.service.core.exception.integration;

import com.rs2.service.core.exception.ApplicationException;
import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 09-12-2026
 * @since 1.0.0
 */

public final class IntegrationException extends ApplicationException {

    public IntegrationException(Throwable cause) {
        this("service-unavailable", cause, HttpStatus.SERVICE_UNAVAILABLE);
    }

    public IntegrationException(String message, Object... messageParameters) {
        this(message, HttpStatus.SERVICE_UNAVAILABLE, messageParameters);
    }

    public IntegrationException(String message, HttpStatus httpStatus, Object... messageParameters) {
        this(message, null, httpStatus, messageParameters);
    }

    public IntegrationException(String message, Throwable cause, HttpStatus httpStatus, Object... messageParameters) {
        super("integration." + message, cause, httpStatus, messageParameters);
    }
}
