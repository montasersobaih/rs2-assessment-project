package com.rs2.service.transactionledger.model.dto.transaction.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.rs2.service.transactionledger.model.TransactionSchema;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

@JsonIgnoreProperties("userId")
public final class GetTransactionResponse extends TransactionSchema {}
