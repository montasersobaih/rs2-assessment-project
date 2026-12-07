package com.rs2.service.authorization.model.dto.token.request;

import com.rs2.service.authorization.model.dto.token.response.VerifyAccessTokenResponse;
import com.rs2.service.core.cqrs.Command;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */
public record VerifyAccessTokenCommand(String token) implements Command<VerifyAccessTokenResponse> {}
