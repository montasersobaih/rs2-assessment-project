package com.rs2.service.core.exception;

import java.util.Objects;
import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 09-12-2026
 * @since 1.0.0
 */

public class ApplicationException extends RuntimeException {

    private static final String EXCEPTION_MESSAGE_KEY_PREFIX = "message.exception.";

    private final HttpStatus httpStatus;

    private final Object[] messageParameters;

    public ApplicationException() {
        this("unhandled", (Throwable) null, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public ApplicationException(Throwable cause) {
        this("unhandled", cause, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public ApplicationException(String message, Object... messageParameters) {
        this(message, null, HttpStatus.INTERNAL_SERVER_ERROR, messageParameters);
    }

    public ApplicationException(String message, Throwable cause, Object... messageParameters) {
        this(message, cause, HttpStatus.INTERNAL_SERVER_ERROR, messageParameters);
    }

    public ApplicationException(String message, HttpStatus httpStatus, Object... messageParameters) {
        this(message, null, httpStatus, messageParameters);
    }

    public ApplicationException(String message, Throwable cause, HttpStatus httpStatus, Object... messageParameters) {
        super(EXCEPTION_MESSAGE_KEY_PREFIX + Objects.requireNonNull(message, "message must not be null"), cause);
        this.httpStatus = Objects.requireNonNull(httpStatus, "httpStatus must not be null");
        this.messageParameters = messageParameters;
    }

    @Override
    public final String getMessage() {
        return super.getMessage();
    }

    public final HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public final Object[] getMessageParameters() {
        return messageParameters;
    }
}
