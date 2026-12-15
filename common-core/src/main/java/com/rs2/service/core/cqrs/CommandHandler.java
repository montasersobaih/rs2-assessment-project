package com.rs2.service.core.cqrs;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */
@FunctionalInterface
public interface CommandHandler<T extends Command<R>, R> {

    R handle(T command);
}
