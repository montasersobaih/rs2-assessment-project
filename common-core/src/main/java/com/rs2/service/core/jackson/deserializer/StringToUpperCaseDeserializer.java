package com.rs2.service.core.jackson.deserializer;

import java.util.Locale;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdScalarDeserializer;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 01-12-2026
 * @since 1.0.0
 */

public final class StringToUpperCaseDeserializer extends StdScalarDeserializer<String> {

    public StringToUpperCaseDeserializer() {
        super(String.class);
    }

    @Override
    public String deserialize(JsonParser parser, DeserializationContext context) {
        return switch (parser.currentToken()) {
            case VALUE_STRING -> parser.getString().trim().toUpperCase(Locale.ROOT);
            default -> null;
        };
    }
}
