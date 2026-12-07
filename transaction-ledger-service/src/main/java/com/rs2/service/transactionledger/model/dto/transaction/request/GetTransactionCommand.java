package com.rs2.service.transactionledger.model.dto.transaction.request;

import com.rs2.service.core.cqrs.Command;
import com.rs2.service.transactionledger.model.dto.transaction.response.GetTransactionResponse;
import java.util.UUID;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 07-12-2026
 * @since 1.0.0
 */

public record GetTransactionCommand(
        UUID transactionId,
        UUID userId
) implements Command<GetTransactionResponse> {}
