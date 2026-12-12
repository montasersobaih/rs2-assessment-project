package com.rs2.service.authorization.model.entity;

import com.rs2.service.authorization.listener.entity.AccountEntityListener;
import com.rs2.service.authorization.model.AccountSchema;
import com.rs2.service.authorization.model.Role;
import com.rs2.service.core.database.converter.BooleanConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 05-12-2026
 * @since 1.0.0
 */

@NoArgsConstructor
@Table(name = "account",
        indexes = {
                @Index(name = "unique_username_idx", columnList = "username", unique = true),
                @Index(name = "activated_idx", columnList = "activated"),
                @Index(name = "created_at_idx", columnList = "created_at")
        }
)
@Entity(name = "account")
@EntityListeners(AccountEntityListener.class)
public final class AccountEntity extends AccountSchema {

    public AccountEntity(UUID id, String username, Role role, Instant createdAt) {
        super(id, username, role, createdAt);
    }

    @Id
    @Override
    @GeneratedValue
    @Column(updatable = false)
    public UUID getId() {
        return super.getId();
    }

    @Override
    @Column(length = 20, nullable = false)
    public String getUsername() {
        return super.getUsername();
    }

    @Override
    @Column(nullable = false)
    public String getPassword() {
        return super.getPassword();
    }

    @Override
    @Column(nullable = false)
    @Convert(converter = BooleanConverter.class)
    public Boolean getActivated() {
        return super.getActivated();
    }

    @Override
    @Column(length = 15)
    @Enumerated(EnumType.STRING)
    public Role getRole() {
        return super.getRole();
    }

    @Override
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    public Instant getCreatedAt() {
        return super.getCreatedAt();
    }

    @Override
    @LastModifiedDate
    @Column(name = "updated_at")
    public Instant getUpdatedAt() {
        return super.getUpdatedAt();
    }
}
