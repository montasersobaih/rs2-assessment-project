package com.rs2.service.core.exception.business;

import com.rs2.service.core.exception.ApplicationException;
import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public class BusinessException extends ApplicationException {

    public BusinessException(String message, Object... messageParameters) {
        this(message, HttpStatus.INTERNAL_SERVER_ERROR, messageParameters);
    }

    public BusinessException(String message, HttpStatus httpStatus, Object... messageParameters) {
        super("business." + message, httpStatus, messageParameters);
    }
}
