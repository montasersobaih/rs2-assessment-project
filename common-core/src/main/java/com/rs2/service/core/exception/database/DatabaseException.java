package com.rs2.service.core.exception.database;

import com.rs2.service.core.exception.ApplicationException;
import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public class DatabaseException extends ApplicationException {

    public DatabaseException(String message, Object... values) {
        this(message, HttpStatus.INTERNAL_SERVER_ERROR, values);
    }

    public DatabaseException(String message, HttpStatus httpStatus, Object... values) {
        super("database." + message, httpStatus, values);
    }
}
