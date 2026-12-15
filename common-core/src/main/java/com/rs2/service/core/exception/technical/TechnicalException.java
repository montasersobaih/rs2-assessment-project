package com.rs2.service.core.exception.technical;

import com.rs2.service.core.exception.ApplicationException;
import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public class TechnicalException extends ApplicationException {

    public TechnicalException(Throwable cause) {
        super(cause);
    }

    public TechnicalException(String message, Object... messageParameters) {
        super("technical." + message, messageParameters);
    }
}
