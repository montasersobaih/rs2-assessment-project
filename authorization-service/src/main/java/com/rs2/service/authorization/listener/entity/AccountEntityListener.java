package com.rs2.service.authorization.listener.entity;

import com.rs2.service.authorization.model.entity.AccountEntity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import java.time.Instant;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public final class AccountEntityListener {

    @PrePersist
    void prePersist(AccountEntity entity) {
        entity.setCreatedAt(Instant.now());
    }

    @PreUpdate

    void preUpdate(AccountEntity entity) {
        entity.setUpdatedAt(Instant.now());
    }
}
