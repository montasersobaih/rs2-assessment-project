package com.rs2.service.authorization.model.dto.user.request;

import com.rs2.service.core.cqrs.Command;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 05-12-2026
 * @since 1.0.0
 */

@Schema(name = "ActivateUserCommand", description = "Payload for activating a user.")
public record ActivateUserCommand(String token) implements Command<String> {}
