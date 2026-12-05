package com.rs2.service.authorization.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.rs2.service.authorization.exception.UndefinedRoleException;
import java.util.Arrays;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 05-12-2026
 * @since 1.0.0
 */

public enum Role {

    SUPER_ADMIN,
    ADMIN,
    USER;
}
