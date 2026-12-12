package com.rs2.service.core.database.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Optional;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 10-12-2026
 * @since 1.0.0
 */

@Converter
public final class BooleanConverter implements AttributeConverter<Boolean, Boolean> {

    @Override
    public Boolean convertToDatabaseColumn(Boolean attribute) {
        return Optional.ofNullable(attribute).orElse(false);
    }

    @Override
    public Boolean convertToEntityAttribute(Boolean dbData) {
        return dbData;
    }
}
