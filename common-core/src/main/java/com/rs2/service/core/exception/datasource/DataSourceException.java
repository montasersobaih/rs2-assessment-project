package com.rs2.service.core.exception.datasource;

import com.rs2.service.core.exception.BaseException;
import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> common-core</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */

public class DataSourceException extends BaseException {

    public DataSourceException(String message) {
        this(message, null, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public DataSourceException(String message, HttpStatus httpStatus) {
        this(message, null, httpStatus);
    }

    public DataSourceException(String message, Throwable cause, HttpStatus httpStatus) {
        super("datasource." + message, cause, httpStatus);
    }
}
