package com.rs2.service.transactionledger.model.dto.transaction.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.rs2.service.core.rest.dto.Pagination;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

@Schema(
        name = "GetTransactionsResponse",
        description = "Response containing a page of transactions.")
@JsonIgnoreProperties("pagination")
public record GetTransactionsResponse(
        @Schema(description = "Transactions in the requested page.")
        List<GetTransactionResponse> transactions,
        @Schema(hidden = true)
        Pagination pagination
) {}
