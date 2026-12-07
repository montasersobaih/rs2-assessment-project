package com.rs2.service.authorization.exception;

import com.rs2.service.core.exception.endpoint.ParameterizedEndpointException;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 05-12-2026
 * @since 1.0.0
 */

public final class UndefinedRoleException extends ParameterizedEndpointException {

    public UndefinedRoleException(String undefinedRole) {
        super("deserialization.role.undefined-value", undefinedRole);
    }
}
