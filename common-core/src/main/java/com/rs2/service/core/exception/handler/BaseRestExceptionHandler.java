package com.rs2.service.core.exception.handler;

import com.rs2.service.core.exception.ApplicationException;
import com.rs2.service.core.rest.dto.RestError;
import com.rs2.service.core.rest.dto.RestResponse;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import tools.jackson.core.JacksonException;
import tools.jackson.core.exc.StreamReadException;
import tools.jackson.databind.exc.InvalidFormatException;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */

@ResponseStatus(HttpStatus.OK)
public abstract class BaseRestExceptionHandler {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    private final MessageSource messageSource;

    protected BaseRestExceptionHandler(MessageSource messageSource) {
        this.messageSource = Objects.requireNonNull(messageSource, "messageSource must not be null");
    }

    @ExceptionHandler(RuntimeException.class)
    private RestResponse<RestError> handle(RuntimeException exception) {
        log.error("An unexpected exception has occurred", exception);
        return error(new ApplicationException(exception));
    }

    protected RestResponse<RestError> handle(JacksonException exception) {
        var caused = Optional.of(exception).map(Throwable::getCause).orElse(exception);
        log.error("Jackson exception has occurred", exception);

        if (caused instanceof ApplicationException ex) {
            return error(ex); //bad request
        } else if (caused instanceof InvalidFormatException ex) {
            log.warn("\tInvalidFormatException:- {}", ex.getValue());
            log.warn("\tInvalidFormatException:- {}", ex.getOriginalMessage());
            log.warn("\tInvalidFormatException:- {}", ex.getPath());
            log.warn("\tInvalidFormatException:- {}", ex.getTargetType());

            return error(new ApplicationException()); // internal server error
        } else if (caused instanceof StreamReadException) {
            return error(new ApplicationException()); // bad request
        }

        return error(new ApplicationException());
    }

    protected final RestResponse<RestError> error(ApplicationException exception) {
        var tMessage = translateMessage(exception.getMessage());
        tMessage = tMessage.formatted(exception.getMessageParameters());
        return new RestResponse<>(new RestError(
                exception.getHttpStatus(),
                List.of(tMessage)
        ));
    }

    protected final String translateMessage(String messageKey) {
        return messageSource.getMessage(messageKey, null, LocaleContextHolder.getLocale());
    }
}
