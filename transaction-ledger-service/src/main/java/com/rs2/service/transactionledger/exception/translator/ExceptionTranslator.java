package com.rs2.service.transactionledger.exception.translator;

import com.rs2.service.core.exception.ApplicationException;
import com.rs2.service.core.exception.business.RecordNotFoundException;
import com.rs2.service.core.exception.technical.TechnicalException;
import com.rs2.service.transactionledger.exception.InvalidCredentialsException;
import jakarta.persistence.NoResultException;
import org.springframework.dao.DataAccessException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public final class ExceptionTranslator {

    public static ApplicationException translate(RuntimeException ex) {
        ApplicationException exception = new TechnicalException(ex);

        if (ex instanceof DataAccessException daex) {
            var cause = daex.getRootCause();

            if (cause instanceof NoResultException) {
                exception = new RecordNotFoundException();
            }
        } else if (ex instanceof AuthenticationException aex) {
            if (ex instanceof BadCredentialsException) {
                exception = new InvalidCredentialsException();
            } else if (ex instanceof InternalAuthenticationServiceException) {
                return translate((RuntimeException) aex.getCause());
            }
        } else if (ex instanceof AccessDeniedException) {
            System.out.println("You are unauthorized to access this resource.");
        }

        return exception;
    }
}
