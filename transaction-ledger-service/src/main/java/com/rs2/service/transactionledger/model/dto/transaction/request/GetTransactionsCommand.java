package com.rs2.service.transactionledger.model.dto.transaction.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.rs2.service.transactionledger.model.dto.transaction.response.GetTransactionsResponse;
import com.rs2.service.core.cqrs.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

@Schema(
        name = "GetTransactionsCommand",
        description = "Query parameters for listing transactions.")
@Setter
@Getter
@NoArgsConstructor
public final class GetTransactionsCommand implements Command<GetTransactionsResponse> {

    @Schema(
            description = "Filter transactions created on or after this date.",
            example = "2026-01-01")
    private LocalDate createdFrom;

    @Schema(
            description = "Filter transactions created on or before this date.",
            example = "2026-12-31")
    private LocalDate createdTo;

    @Schema(
            description = "Page number to retrieve. Defaults to 1.",
            example = "1",
            defaultValue = "1",
            minimum = "1")
    private int pageNumber = 1;

    @Schema(
            description = "Number of transactions per page. Defaults to 10.",
            example = "10",
            defaultValue = "10",
            minimum = "1")
    private int pageSize = 10;

    @JsonIgnore
    private UUID userId;
}
