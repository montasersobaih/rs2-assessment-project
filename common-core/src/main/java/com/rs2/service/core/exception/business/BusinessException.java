package com.rs2.service.core.exception.business;

import com.rs2.service.core.exception.BaseException;
import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public class BusinessException extends BaseException {

    public BusinessException(String message) {
        this(message, null, HttpStatus.BAD_REQUEST);
    }

    public BusinessException(String message, HttpStatus httpStatus) {
        this(message, null, httpStatus);
    }

    public BusinessException(String message, Throwable cause, HttpStatus httpStatus) {
        super("business." + message, cause, httpStatus);
    }
}
