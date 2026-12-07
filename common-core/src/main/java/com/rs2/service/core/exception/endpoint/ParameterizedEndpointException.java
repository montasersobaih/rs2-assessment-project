package com.rs2.service.core.exception.endpoint;

import com.rs2.service.core.exception.ParameterizedBaseException;
import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public class ParameterizedEndpointException extends ParameterizedBaseException {

    public ParameterizedEndpointException(String message, String... values) {
        this(message, null, HttpStatus.BAD_REQUEST, values);
    }

    public ParameterizedEndpointException(String message, HttpStatus httpStatus, String... values) {
        this(message, null, httpStatus, values);
    }

    public ParameterizedEndpointException(String message, Throwable cause, HttpStatus httpStatus, String... values) {
        super("endpoint." + message, cause, httpStatus, values);
    }
}
