package com.rs2.service.core.exception.datasource;

import com.rs2.service.core.exception.BaseException;
import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */

public final class RecordNotFoundException extends DataSourceException {

    public RecordNotFoundException() {
        super("record.not-found", HttpStatus.NOT_FOUND);
    }
}
