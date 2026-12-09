package com.rs2.service.core.cqrs;

import com.rs2.service.core.exception.technical.CQRSHandlerNotFoundException;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */

@Component
public final class CommandExecutor {

    private final ApplicationContext aContext;

    @Autowired
    public CommandExecutor(ApplicationContext aContext) {
        this.aContext = aContext;
    }

    @SuppressWarnings("unchecked")
    public <T extends Command<R>, R> R execute(T command) {
        var handlerName = command.handlerName();

        try {
            return ((CommandHandler<T, R>) aContext.getBean(handlerName)).handle(command);
        } catch (NoSuchBeanDefinitionException ex) {
            handlerName = StringUtils.capitalize(handlerName);
            throw new CQRSHandlerNotFoundException(handlerName);
        }
    }
}
