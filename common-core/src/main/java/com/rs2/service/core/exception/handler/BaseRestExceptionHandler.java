package com.rs2.service.core.exception.handler;

import com.rs2.service.core.exception.BaseException;
import com.rs2.service.core.exception.technical.TechnicalException;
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
public abstract class RestBaseExceptionHandler {

    private static final String MESSAGE_KEY_PREFIX = "message.";

    protected final Logger log = LoggerFactory.getLogger(getClass());

    private final MessageSource messageSource;

    protected RestBaseExceptionHandler(MessageSource messageSource) {
        this.messageSource = Objects.requireNonNull(messageSource, "messageSource must not be null");
    }

    @ExceptionHandler(RuntimeException.class)
    private RestResponse<?> handle(RuntimeException exception) {
        log.error("Unhandled exception thrown", exception);
        return error(new TechnicalException());
    }

    protected RestResponse<?> handle(JacksonException exception) {
        var caused = Optional.of(exception).map(Throwable::getCause).orElse(exception);
        log.error("Jackson Error: {}", exception.getMessage());

        if (caused instanceof BaseException e) {
            return error(e); //bad request
        } else if (caused instanceof InvalidFormatException e) {
            log.warn("\tInvalidFormatException:- {}", e.getValue());
            log.warn("\tInvalidFormatException:- {}", e.getOriginalMessage());
            log.warn("\tInvalidFormatException:- {}", e.getPath());
            log.warn("\tInvalidFormatException:- {}", e.getTargetType());

            return error(new TechnicalException()); // internal server error
        } else if (caused instanceof StreamReadException) {
            return error(new TechnicalException()); // bad request
        }

        return error(new TechnicalException());
    }

    protected final RestResponse<?> error(BaseException exception) {
        var tMessage = translateMessage(exception.getMessage());
        return new RestResponse<>(new RestError(
                exception.getHttpStatus(),
                List.of(tMessage)
        ));
    }

    protected final String translateMessage(String messageKey) {
        return messageSource.getMessage(
                MESSAGE_KEY_PREFIX + messageKey, null, LocaleContextHolder.getLocale());
    }
}
