package com.rs2.service.authorization.model.dto.account.response;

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
        name = "GetAccountsResponse",
        description = "Response containing a page of accounts.")
@JsonIgnoreProperties("pagination")
public record GetAccountsResponse(
        @Schema(description = "Accounts in the requested page.")
        List<GetAccountResponse> accounts,
        @Schema(hidden = true)
        Pagination pagination
) {}
