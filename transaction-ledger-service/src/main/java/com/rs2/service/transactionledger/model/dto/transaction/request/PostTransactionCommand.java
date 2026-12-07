package com.rs2.service.transactionledger.model.dto.transaction.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.rs2.service.core.cqrs.Command;
import com.rs2.service.transactionledger.model.TransactionSchema;
import com.rs2.service.transactionledger.model.dto.transaction.response.PostTransactionResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.UUID;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 05-12-2026
 * @since 1.0.0
 */

@Schema(name = "PostTransactionCommand", description = "Payload for creating an transaction.")
public final class PostTransactionCommand extends TransactionSchema implements Command<PostTransactionResponse> {

    @Override
    @JsonIgnore
    public UUID getId() {
        return super.getId();
    }

    @Override
    @JsonIgnore
    public UUID getUserId() {
        return super.getUserId();
    }

    @Override
    @JsonIgnore
    public Instant getCreatedAt() {
        return super.getCreatedAt();
    }
}
