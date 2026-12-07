package com.rs2.service.authorization.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Arrays;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public enum TokenType {

    ACTIVATION,
    ACCESS,
    REFRESH;

    @JsonCreator
    public static TokenType find(String type) {
        return Arrays.stream(values())
                .map(Enum::name)
                .filter(type::equalsIgnoreCase)
                .findFirst()
                .map(TokenType::valueOf)
                .orElseThrow(() -> new RuntimeException(type));
    }
}
