package com.rs2.service.transactionledger.model.dto.transaction.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.rs2.service.transactionledger.model.TransactionSchema;
import java.util.UUID;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public final class GetTransactionResponse extends TransactionSchema {

    @Override
    @JsonIgnore
    public UUID getUserId() {
        return super.getUserId();
    }
}
