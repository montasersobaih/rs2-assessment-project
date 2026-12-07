package com.rs2.service.transactionledger.model.entity;

import com.rs2.service.transactionledger.listener.entity.TransactionEntityListener;
import com.rs2.service.transactionledger.model.TransactionSchema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 05-12-2026
 * @since 1.0.0
 */

@NoArgsConstructor
@Table(
        name = "transaction",
        indexes = @Index(name = "transaction_created_at_idx", columnList = "created_at"))
@Entity(name = "transaction")
@EntityListeners(TransactionEntityListener.class)
public final class TransactionEntity extends TransactionSchema {

    @Id
    @Override
    @GeneratedValue
    @Column(updatable = false, nullable = false)
    public UUID getId() {
        return super.getId();
    }

    @Override
    @Column(nullable = false)
    public BigDecimal getAmount() {
        return super.getAmount();
    }

    @Override
    @Column(length = 3, nullable = false)
    public String getCurrency() {
        return super.getCurrency();
    }

    @Override
    @Column(nullable = false)
    public String getDescription() {
        return super.getDescription();
    }

    @Override
    @Column(length = 34, nullable = false)
    public String getIban() {
        return super.getIban();
    }

    @Override
    @Column(name = "user_id", nullable = false, updatable = false)
    public UUID getUserId() {
        return super.getUserId();
    }

    @Override
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    public Instant getCreatedAt() {
        return super.getCreatedAt();
    }
}
