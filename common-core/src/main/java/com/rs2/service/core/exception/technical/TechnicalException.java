package com.rs2.service.core.exception.technical;

import com.rs2.service.core.exception.BaseException;
import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public class TechnicalException extends BaseException {

    public TechnicalException() {
        this("unhandled");
    }

    public TechnicalException(Throwable cause) {
        this("unhandled", cause, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public TechnicalException(String message) {
        this(message, null, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public TechnicalException(String message, HttpStatus httpStatus) {
        this(message, null, httpStatus);
    }

    public TechnicalException(String message, Throwable cause, HttpStatus httpStatus) {
        super("technical." + message, cause, httpStatus);
    }
}
