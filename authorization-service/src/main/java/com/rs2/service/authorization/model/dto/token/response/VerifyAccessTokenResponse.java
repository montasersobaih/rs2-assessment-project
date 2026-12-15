package com.rs2.service.authorization.model.dto.token.response;

import java.util.List;
import java.util.UUID;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public record VerifyAccessTokenResponse(
        UUID id,
        String username,
        List<String> authorities
) {}