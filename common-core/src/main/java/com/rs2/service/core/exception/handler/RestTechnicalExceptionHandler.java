package com.rs2.service.core.exception.handler;

import com.rs2.service.core.exception.technical.CQRSHandlerNotFoundException;
import com.rs2.service.core.exception.technical.TechnicalException;
import com.rs2.service.core.rest.dto.RestResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * <p><b>Project:</b> common-core</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */

@RestControllerAdvice
public final class RestTechnicalExceptionHandler extends RestBaseExceptionHandler {

    @Autowired
    public RestTechnicalExceptionHandler(MessageSource messageSource) {
        super(messageSource);
    }

    @ExceptionHandler(CQRSHandlerNotFoundException.class)
    private RestResponse<?> handle(CQRSHandlerNotFoundException exception) {
        var message = super.translateMessage(exception.getMessage());
        log.error("CQRS handler not found: {}", message.formatted(exception.getHandlerName()));
        return error(new TechnicalException());
    }

    @ExceptionHandler(TechnicalException.class)
    private RestResponse<?> handle(TechnicalException exception) {
        log.warn("Technical exception: {}", super.translateMessage(exception.getMessage()));
        return error(exception);
    }
}
