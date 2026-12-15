package com.rs2.service.core.exception;

import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 05-12-2026
 * @since 1.0.0
 */

public class ParameterizedBaseException extends BaseException {

    private final String[] values;

    protected ParameterizedBaseException(String message, String... values) {
        this(message, null, HttpStatus.INTERNAL_SERVER_ERROR, values);
    }

    protected ParameterizedBaseException(String message, Throwable cause, String... values) {
        this(message, cause, HttpStatus.INTERNAL_SERVER_ERROR, values);
    }

    protected ParameterizedBaseException(String message, HttpStatus httpStatus, String... values) {
        this(message, null, httpStatus, values);
    }

    protected ParameterizedBaseException(String message, Throwable cause, HttpStatus httpStatus, String... values) {
        super(message, cause, httpStatus);
        this.values = values;
    }

    public final String[] getValues() {
        return values;
    }
}
