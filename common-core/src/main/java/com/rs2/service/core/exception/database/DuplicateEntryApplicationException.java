package com.rs2.service.core.exception.datasource;

import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */

public final class DuplicateEntryException extends ParameterizedDataSourceException {

    public DuplicateEntryException(String... values) {
        this("entry.duplicate", HttpStatus.CONFLICT, values);
    }

    public DuplicateEntryException(String message, HttpStatus httpStatus, String... values) {
        super(message, httpStatus, values);
    }
}
