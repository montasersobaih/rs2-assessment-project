package com.rs2.service.authorization.model.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

@Schema(
        name = "RegisterUserResponse",
        description = "Response containing the activation token of the user.")
public record RegisterUserResponse(
        @Schema(
                description = "Activation token of the newly created user.",
                format = "token",
                example = "a8f3c91d7e2b4f609a5c1d8e3f7b2a6c")
        String token
) {}
