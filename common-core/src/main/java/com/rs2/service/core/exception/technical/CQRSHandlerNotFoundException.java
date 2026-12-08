package com.rs2.service.core.exception.technical;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */

public final class CQRSHandlerNotFoundException extends ParameterizedTechnicalException {

    public CQRSHandlerNotFoundException(String handlerName) {
        super("cqrs.handler-not-found", new String[]{handlerName});
    }
}