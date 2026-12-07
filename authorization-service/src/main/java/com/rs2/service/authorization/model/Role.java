package com.rs2.service.authorization.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.rs2.service.authorization.exception.UndefinedRoleException;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Arrays;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 05-12-2026
 * @since 1.0.0
 */

@Schema(description = "Account role.")
public enum Role {

    SUPER_ADMIN,
    ADMIN,
    USER;

    @JsonCreator
    public static Role find(String type) {
        return Arrays.stream(values())
                .map(Enum::name)
                .filter(type::equalsIgnoreCase)
                .findFirst()
                .map(Role::valueOf)
                .orElseThrow(() -> new UndefinedRoleException(type));
    }
}
