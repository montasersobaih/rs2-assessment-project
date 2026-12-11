package com.rs2.service.core.exception.handler;

import com.rs2.service.core.exception.ApplicationException;
import com.rs2.service.core.exception.business.DuplicateEntryException;
import com.rs2.service.core.exception.business.RecordNotFoundException;
import com.rs2.service.core.exception.endpoint.security.InvalidCredentialsException;
import com.rs2.service.core.rest.dto.RestError;
import com.rs2.service.core.rest.dto.RestResponse;
import jakarta.persistence.NoResultException;
import java.sql.SQLException;
import java.util.Optional;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tools.jackson.core.exc.StreamReadException;
import tools.jackson.databind.DatabindException;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */

@RestControllerAdvice
public final class ControllerRestExceptionHandler extends BaseRestExceptionHandler {

    public ControllerRestExceptionHandler(MessageSource messageSource) {
        super(messageSource);
    }

    // ==================================================
    //                 HANDLED EXCEPTIONS
    // ==================================================

    @ExceptionHandler(ApplicationException.class)
    private RestResponse<RestError> handle(ApplicationException exception) {
        Optional.ofNullable(exception.getCause()).ifPresent(Throwable::printStackTrace);
        log.error("An handled exception has occurred: {}", exception.getMessage());
        return error(exception);
    }

    // ==================================================
    //                 ENDPOINT EXCEPTIONS
    // ==================================================

    @ExceptionHandler(HttpMessageNotReadableException.class)
    private RestResponse<RestError> handle(HttpMessageNotReadableException exception) {
        Throwable caused = exception.getCause();

        if (caused instanceof DatabindException e) {
            return handle(e);
        } else if (caused instanceof StreamReadException e) {
            return handle(e);
        }

        log.error("HttpMessageNotReadableException: {}", exception.getMessage());
        return error(new ApplicationException());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    private RestResponse<RestError> handle(MethodArgumentNotValidException exception) {
        var reasons = exception.getFieldErrors()
                .stream()
                .map(field -> "%s value %s".formatted(field.getField(), field.getDefaultMessage()))
                .toList();

        log.warn("MethodArgumentNotReadableException: {}", exception.getMessage());
        return new RestResponse<>(new RestError(HttpStatus.BAD_REQUEST, reasons));
    }

    // ==================================================
    //                 DATABASE EXCEPTIONS
    // ==================================================

    @ExceptionHandler(DataAccessException.class)
    private RestResponse<RestError> handle(DataAccessException exception) {
        var tException = new ApplicationException(exception);

        var cause = exception.getRootCause();
        if (cause instanceof SQLException) {
            var message = cause.getMessage();
            if (message.contains("duplicate key")) {
                message = message.replaceAll("ERROR:\\s*|\\R\\s*Detail", "");
                tException = new DuplicateEntryException(message);
            }
        } else if (cause instanceof NoResultException) {
            tException = new RecordNotFoundException();
        }

        return error(tException);
    }

    // ==================================================
    //              AUTHENTICATION EXCEPTIONS
    // ==================================================

    @ExceptionHandler(AuthenticationException.class)
    private RestResponse<RestError> handle(AuthenticationException exception) {
        var tException = new ApplicationException(exception);

        if (exception instanceof BadCredentialsException) {
            tException = new InvalidCredentialsException();
        } else if (exception instanceof InternalAuthenticationServiceException) {
            return handle((AuthenticationException) exception.getCause());
        }

        log.warn("Authentication failure: {}", exception.getMessage());
        return error(tException);
    }

    @ExceptionHandler(AccessDeniedException.class)
    private RestResponse<RestError> handle(AccessDeniedException exception) {
        log.warn("Access denied: {}", exception.getMessage());
        System.out.println("You are unauthorized to access this resource.");
        return error(new ApplicationException("unhandled", HttpStatus.FORBIDDEN));
    }
}
