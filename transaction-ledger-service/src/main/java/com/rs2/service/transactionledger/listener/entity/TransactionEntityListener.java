package com.rs2.service.transactionledger.listener.entity;

import com.rs2.service.transactionledger.model.entity.TransactionEntity;
import jakarta.persistence.PrePersist;
import java.time.Instant;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public final class TransactionEntityListener {

    @PrePersist
    void prePersist(TransactionEntity entity) {
        entity.setCreatedAt(Instant.now());
    }
}
