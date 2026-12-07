package com.rs2.service.authorization.repository;

import com.rs2.service.authorization.model.TokenType;
import com.rs2.service.authorization.model.entity.TokenEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.JoinType;
import jakarta.transaction.Transactional;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 04-12-2026
 * @since 1.0.0
 */

@Repository
public class TokenRepository {

    @PersistenceContext
    private final EntityManager entityManager;

    private final CriteriaBuilder cBuilder;

    @Autowired
    public TokenRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
        this.cBuilder = entityManager.getCriteriaBuilder();
    }

    public TokenEntity findByToken(String token, TokenType type) {
        var query = cBuilder.createQuery(TokenEntity.class);
        var root = query.from(TokenEntity.class);
        var join = root.join("account", JoinType.INNER);

        query.select(root).where(
                cBuilder.greaterThan(root.get("expiresAt"), Instant.now()),
                cBuilder.equal(root.get("type"), type),
                cBuilder.equal(root.get("token"), token)
        );

        return entityManager.createQuery(query).getSingleResult();
    }

    @Transactional
    public String save(TokenEntity entity) {
        entityManager.persist(entity);
        return entity.getToken();
    }
}
