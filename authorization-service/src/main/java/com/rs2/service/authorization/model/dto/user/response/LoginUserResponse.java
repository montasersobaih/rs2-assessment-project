package com.rs2.service.authorization.model.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

@Schema(
        name = "LoginUserResponse",
        description = "Response containing generated access and refresh token of the user.")
public record LoginUserResponse(
        @Schema(
                description = "Access token of the logged in user.",
                format = "access_token",
                example = "a8f3c91d7e2b4f609a5c1d8e3f7b2a6c")
        String accessToken,
        @Schema(
                description = "Refresh token of the logged in user.",
                format = "refresh_token",
                example = "a8f3c91d7e2b4f609a5c1d8e3f7b2a6c")
        String refreshToken
) {}
