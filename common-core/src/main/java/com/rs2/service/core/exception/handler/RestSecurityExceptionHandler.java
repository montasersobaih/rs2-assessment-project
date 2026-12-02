package com.rs2.service.core.exception.handler;

import com.rs2.service.core.exception.technical.TechnicalException;
import com.rs2.service.core.rest.dto.RestResponse;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * <p><b>Project:</b> common-core</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */

@RestControllerAdvice
public final class RestSecurityExceptionHandler extends RestBaseExceptionHandler {

    public RestSecurityExceptionHandler(MessageSource messageSource) {
        super(messageSource);
    }

    @ExceptionHandler(AccessDeniedException.class)
    private RestResponse<?> handle(AccessDeniedException exception) {
        log.warn("Access denied: {}", exception.getMessage());
        return error(new TechnicalException("unhandled", HttpStatus.FORBIDDEN));
    }
}