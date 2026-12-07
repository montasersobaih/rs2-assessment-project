package com.rs2.service.authorization.model.entity;

import com.rs2.service.authorization.model.TokenType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "token",
        indexes = {
                @Index(name = "token_type_idx", columnList = "type"),
                @Index(name = "expires_at_idx", columnList = "expires_at")})
@Entity(name = "token")
public final class TokenEntity {

    @Id
    @Column(updatable = false)
    private String token;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private TokenType type;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @CreatedDate
    @Column(name = "expires_at", nullable = false, updatable = false)
    private Instant expiresAt;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.DETACH, CascadeType.REFRESH})
    @JoinColumn(name = "account_id", referencedColumnName = "id")
    private AccountEntity account;
}
