package com.rs2.service.core.exception.technical;

import com.rs2.service.core.exception.ParameterizedBaseException;
import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public class ParameterizedTechnicalException extends ParameterizedBaseException {

    public ParameterizedTechnicalException(String... values) {
        this("unhandled-parameterized", values);
    }

    public ParameterizedTechnicalException(Throwable cause, String... values) {
        this("unhandled-parameterized", cause, HttpStatus.INTERNAL_SERVER_ERROR, values);
    }

    public ParameterizedTechnicalException(String message, String... values) {
        this(message, null, HttpStatus.INTERNAL_SERVER_ERROR, values);
    }

    public ParameterizedTechnicalException(String message, HttpStatus httpStatus, String... values) {
        this(message, null, httpStatus, values);
    }

    public ParameterizedTechnicalException(String message, Throwable cause, HttpStatus httpStatus, String... values) {
        super("technical." + message, cause, httpStatus, values);
    }
}
