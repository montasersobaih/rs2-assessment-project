package com.rs2.service.authorization.exception.translator;

import com.rs2.service.authorization.exception.InvalidCredentialsException;
import com.rs2.service.core.exception.ApplicationException;
import com.rs2.service.core.exception.business.DuplicateEntryException;
import com.rs2.service.core.exception.business.RecordNotFoundException;
import jakarta.persistence.NoResultException;
import java.sql.SQLException;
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
        var exception = new ApplicationException(ex);

        if (ex instanceof DataAccessException daex) {
            var cause = daex.getRootCause();

            if (cause instanceof SQLException sqlex) {
                var message = sqlex.getMessage();
                if (message.contains("duplicate key")) {
                    message = message.replaceAll("ERROR:\\s*|\\R\\s*Detail", "");
                    exception = new DuplicateEntryException(message);
                }
            } else if (cause instanceof NoResultException) {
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
