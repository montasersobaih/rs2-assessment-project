package com.rs2.service.authorization.model.dto.account.request;

import com.rs2.service.authorization.model.dto.account.response.GetAccountsResponse;
import com.rs2.service.core.cqrs.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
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
        name = "GetAccountsCommand",
        description = "Query parameters for listing accounts.")
@Setter
@Getter
@NoArgsConstructor
public final class GetAccountsCommand implements Command<GetAccountsResponse> {

    @Schema(
            description = "Filter accounts created on or after this date.",
            example = "2026-01-01")
    private LocalDate createdFrom;

    @Schema(
            description = "Filter accounts created on or before this date.",
            example = "2026-12-31")
    private LocalDate createdTo;

    @Schema(
            description = "Page number to retrieve. Defaults to 1.",
            example = "1",
            defaultValue = "1",
            minimum = "1")
    private int pageNumber = 1;

    @Schema(
            description = "Number of accounts per page. Defaults to 10.",
            example = "10",
            defaultValue = "10",
            minimum = "1")
    private int pageSize = 10;
}
