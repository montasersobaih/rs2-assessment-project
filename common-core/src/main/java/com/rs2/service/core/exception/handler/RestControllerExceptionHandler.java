package com.rs2.service.core.exception.handler;

import com.rs2.service.core.exception.BaseException;
import com.rs2.service.core.exception.ParameterizedBaseException;
import com.rs2.service.core.exception.technical.ParameterizedTechnicalException;
import com.rs2.service.core.exception.technical.TechnicalException;
import com.rs2.service.core.rest.dto.RestError;
import com.rs2.service.core.rest.dto.RestResponse;
import java.util.Objects;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tools.jackson.core.exc.StreamReadException;
import tools.jackson.databind.DatabindException;

/**
 * <p><b>Project:</b> common-core</p>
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
        var message = super.translateMessage(exception.getMessage());
        log.error("Exception: {}", message.formatted(exception.getValues()));
        return error(new TechnicalException());
    }

    @ExceptionHandler(BaseException.class)
    private RestResponse<?> handle(BaseException exception) {
        log.error("Exception: {}", super.translateMessage(exception.getMessage()));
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
                .map(FieldError::getDefaultMessage)
                .filter(Objects::nonNull)
                .map(this::translateMessage)
                .toList();

        log.warn("MethodArgumentNotReadableException: {}", exception.getMessage());
        return new RestResponse<>(new RestError(HttpStatus.BAD_REQUEST, reasons));
    }
}
