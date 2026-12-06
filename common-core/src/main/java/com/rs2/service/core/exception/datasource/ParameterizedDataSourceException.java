package com.rs2.service.core.exception.datasource;

import com.rs2.service.core.exception.ParameterizedBaseException;
import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public class ParameterizedDataSourceException extends ParameterizedBaseException {

    public ParameterizedDataSourceException(String message, String... values) {
        this(message, null, HttpStatus.INTERNAL_SERVER_ERROR, values);
    }

    public ParameterizedDataSourceException(String message, HttpStatus httpStatus, String... values) {
        this(message, null, httpStatus, values);
    }

    public ParameterizedDataSourceException(String message, Throwable cause, HttpStatus httpStatus, String... values) {
        super("datasource." + message, cause, httpStatus, values);
    }
}
