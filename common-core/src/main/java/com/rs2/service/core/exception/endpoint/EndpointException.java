package com.rs2.service.core.exception.endpoint;

import com.rs2.service.core.exception.BaseException;
import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> common-core</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */

public class EndpointException extends BaseException {

    public EndpointException(String message) {
        this(message, null, HttpStatus.BAD_REQUEST);
    }

    public EndpointException(String message, HttpStatus httpStatus) {
        this(message, null, httpStatus);
    }

    public EndpointException(String message, Throwable cause, HttpStatus httpStatus) {
        super("endpoint." + message, cause, httpStatus);
    }
}
