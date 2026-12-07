package com.rs2.service.authorization.model.dto.account.request;

import com.rs2.service.authorization.model.dto.account.response.GetAccountResponse;
import com.rs2.service.core.cqrs.Command;
import java.util.UUID;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public record GetAccountCommand(UUID id) implements Command<GetAccountResponse> {}
