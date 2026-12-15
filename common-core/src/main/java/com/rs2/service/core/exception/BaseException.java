package com.rs2.service.core.exception;

import java.util.Objects;
import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> common-core</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */

public abstract class BaseException extends RuntimeException {

    private final HttpStatus httpStatus;

    protected BaseException(String message) {
        this(message, null, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    protected BaseException(String message, Throwable cause) {
        this(message, cause, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    protected BaseException(String message, HttpStatus httpStatus) {
        this(message, null, httpStatus);
    }

    protected BaseException(String message, Throwable cause, HttpStatus httpStatus) {
        super("exception." + Objects.requireNonNull(message, "message must not be null"), cause);
        this.httpStatus = Objects.requireNonNull(httpStatus, "httpStatus must not be null");
    }

    public final HttpStatus getHttpStatus() {
        return httpStatus;
    }

    @Override
    public final String getMessage() {
        return super.getMessage();
    }
}