package com.rs2.service.core.exception.handler;

import com.rs2.service.core.exception.technical.TechnicalException;
import com.rs2.service.core.rest.dto.RestResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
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
public final class RestDataSourceExceptionHandler extends RestBaseExceptionHandler {

    private static final String DUPLICATE_ENTRY = "Duplicate entry";

    @Autowired
    public RestDataSourceExceptionHandler(MessageSource messageSource) {
        super(messageSource);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    private RestResponse<?> handle(DataIntegrityViolationException exception) {
        var message = exception.getMostSpecificCause().getMessage();
        log.warn("Data integrity violation: {}", message);
        return error(new TechnicalException());
    }
}
