package com.rs2.service.transactionledger.model.dto.transaction.response;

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
        name = "PostAccountResponse",
        description = "Response containing the created account ID.")
public record PostTransactionResponse(
        @Schema(
                description = "UUID of the newly created account.",
                format = "uuid",
                example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID id
) {}
