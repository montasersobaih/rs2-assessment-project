package com.rs2.service.core.exception.technical;

/**
 * <p><b>Project:</b> common-core</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */

public final class CQRSHandlerNotFoundException extends TechnicalException {

    private final String handlerName;

    public CQRSHandlerNotFoundException(String handlerName) {
        super("cqrs.handler-not-found");
        this.handlerName = handlerName;
    }

    public String getHandlerName() {
        return handlerName;
    }
}