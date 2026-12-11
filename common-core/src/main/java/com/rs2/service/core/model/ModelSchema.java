package com.rs2.service.core.model;

import com.rs2.service.core.exception.technical.TechnicalException;
import org.springframework.beans.BeanUtils;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 09-12-2026
 * @since 1.0.0
 */

public interface ModelSchema {

    default <T extends ModelSchema> T mapTo(Class<T> cls) {
        T object;

        try {
            object = cls.getDeclaredConstructor().newInstance();
            BeanUtils.copyProperties(object, this);
        } catch (ReflectiveOperationException ex) {
            throw new TechnicalException(ex);
        }

        return object;
    }
}
