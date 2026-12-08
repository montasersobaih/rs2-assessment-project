package com.rs2.service.core.exception.handler;

import com.rs2.service.core.exception.BaseException;
import com.rs2.service.core.exception.ParameterizedBaseException;
import com.rs2.service.core.exception.technical.TechnicalException;
import com.rs2.service.core.rest.dto.RestError;
import com.rs2.service.core.rest.dto.RestResponse;
import java.util.List;
import java.util.Optional;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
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
public final class RestControllerExceptionHandler extends RestBaseExceptionHandler {

    public RestControllerExceptionHandler(MessageSource messageSource) {
        super(messageSource);
    }

    @ExceptionHandler(ParameterizedBaseException.class)
    private RestResponse<?> handle(ParameterizedBaseException exception) {
        Optional.ofNullable(exception.getCause()).ifPresent(Throwable::printStackTrace);

        var tMessage = super.translateMessage(exception.getMessage());
        var fMessage = tMessage.formatted(exception.getValues());
        log.error("Exception: {}", fMessage);
        return new RestResponse<>(new RestError(exception.getHttpStatus(), List.of(fMessage)));
    }

    @ExceptionHandler(BaseException.class)
    private RestResponse<?> handle(BaseException exception) {
        Optional.ofNullable(exception.getCause()).ifPresent(Throwable::printStackTrace);

        var tMessage = super.translateMessage(exception.getMessage());
        log.error("Exception: {}", tMessage);
        return error(exception);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    private RestResponse<?> handle(HttpMessageNotReadableException exception) {
        Throwable caused = exception.getCause();

        if (caused instanceof DatabindException e) {
            return handle(e);
        } else if (caused instanceof StreamReadException e) {
            return handle(e);
        }

        log.error("HttpMessageNotReadableException: {}", exception.getMessage());
        return error(new TechnicalException());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    private RestResponse<?> handle(MethodArgumentNotValidException exception) {
        var reasons = exception.getFieldErrors()
                .stream()
                .map(field -> "%s value %s".formatted(field.getField(), field.getDefaultMessage()))
                .toList();

        log.warn("MethodArgumentNotReadableException: {}", exception.getMessage());
        return new RestResponse<>(new RestError(HttpStatus.BAD_REQUEST, reasons));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    private RestResponse<?> handle(DataIntegrityViolationException exception) {
        var message = exception.getMostSpecificCause().getMessage();
        log.warn("Data integrity violation: {}", message);
        return error(new TechnicalException());
    }

    @ExceptionHandler(AccessDeniedException.class)
    private RestResponse<?> handle(AccessDeniedException exception) {
        log.warn("Access denied: {}", exception.getMessage());
        return error(new TechnicalException("unhandled", HttpStatus.FORBIDDEN));
    }
}
