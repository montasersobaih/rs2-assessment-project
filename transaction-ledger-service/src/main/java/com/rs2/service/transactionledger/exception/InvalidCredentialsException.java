package com.rs2.service.transactionledger.exception;

import com.rs2.service.core.exception.business.BusinessException;
import org.springframework.http.HttpStatus;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public final class InvalidCredentialsException extends BusinessException {

    public InvalidCredentialsException() {
        super("credentials.invalid", HttpStatus.UNAUTHORIZED);
    }
}
