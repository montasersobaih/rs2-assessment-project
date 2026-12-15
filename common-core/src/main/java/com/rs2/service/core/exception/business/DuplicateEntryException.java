package com.rs2.service.core.exception.business;

import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public final class DuplicateEntryException extends BusinessException {

    public DuplicateEntryException(Object... values) {
        super("entry.duplicate", HttpStatus.CONFLICT, values);
    }
}
