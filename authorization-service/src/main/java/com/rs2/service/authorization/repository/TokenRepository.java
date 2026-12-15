package com.rs2.service.authorization.repository;

import com.rs2.service.authorization.model.TokenType;
import com.rs2.service.authorization.model.entity.TokenEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.JoinType;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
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


    /**
     * SELECT t.*
     * FROM token t
     * INNER JOIN account a ON t.account_id = a.id
     * WHERE t.type IN ('ACCESS', 'REFRESH')
     * AND t.expires_at > NOW()
     * AND a.username = 'username'
     * AND t.created_at = (
     * SELECT MAX(st.created_at)
     * FROM token st
     * WHERE st.account_id = t.account_id
     * AND st.type = t.type
     * AND st.expires_at > NOW()
     * )
     * ORDER BY t.type, t.created_at DESC;
     */
    public Map<TokenType, TokenEntity> findValidTokens(String username) {
        var criteriaQuery = cBuilder.createQuery(TokenEntity.class);
        var criteriaQueryRoot = criteriaQuery.from(TokenEntity.class);
        var criteriaQueryJoin = criteriaQueryRoot.join("account");

        // Subquery to find the latest creation timestamp
        // for the same account and criteriaQueryRoot type.
        var latestCreatedAt = criteriaQuery.subquery(Instant.class);
        var latestToken = latestCreatedAt.from(TokenEntity.class);

        latestCreatedAt
                .select(cBuilder.greatest(latestToken.<Instant>get("createdAt")))
                .where(
                        cBuilder.equal(latestToken.get("account"), criteriaQueryRoot.get("account")),
                        cBuilder.equal(latestToken.get("type"), criteriaQueryRoot.get("type")),
                        cBuilder.greaterThan(latestToken.get("expiresAt"), Instant.now())
                );

        // Main query
        criteriaQuery
                .select(criteriaQueryRoot)
                .where(
                        cBuilder.equal(criteriaQueryJoin.get("username"), username),
                        criteriaQueryRoot.get("type").in(TokenType.ACCESS, TokenType.REFRESH),
                        cBuilder.greaterThan(criteriaQueryRoot.get("expiresAt"), Instant.now()),
                        cBuilder.equal(criteriaQueryRoot.get("createdAt"), latestCreatedAt)
                )
                .orderBy(cBuilder.asc(criteriaQueryRoot.get("type")));

        return entityManager
                .createQuery(criteriaQuery)
                .getResultStream()
                .collect(Collectors.toMap(
                        TokenEntity::getType,
                        Function.identity()
                ));
    }

    @Transactional
    public String save(TokenEntity entity) {
        entityManager.persist(entity);
        return entity.getToken();
    }
}
