package com.rs2.service.core.cqrs;

import com.rs2.service.core.utilities.StringUtils;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */
public interface Command<R> {

    default String handlerName() {
        return StringUtils.deCapitalize(getClass().getSimpleName()).concat("Handler");
    }
}
