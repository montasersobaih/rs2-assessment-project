package com.rs2.service.core.exception.endpoint;

import com.rs2.service.core.exception.ApplicationException;
import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public class EndpointException extends ApplicationException {

    public EndpointException(String message, Object... values) {
        this(message, HttpStatus.BAD_REQUEST, values);
    }

    public EndpointException(String message, HttpStatus httpStatus, Object... values) {
        super("endpoint." + message, httpStatus, values);
    }
}
