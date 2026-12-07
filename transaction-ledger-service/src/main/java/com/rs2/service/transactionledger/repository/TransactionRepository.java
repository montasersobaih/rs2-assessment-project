package com.rs2.service.transactionledger.repository;

import com.rs2.service.transactionledger.model.entity.TransactionEntity;
import com.rs2.service.transactionledger.repository.criteria.SearchCriteria;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Repository;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 04-12-2026
 * @since 1.0.0
 */

@Repository
public class TransactionRepository {

    @PersistenceContext
    private final EntityManager entityManager;

    private final CriteriaBuilder cBuilder;

    @Autowired
    public TransactionRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
        this.cBuilder = entityManager.getCriteriaBuilder();
    }

    public Page<TransactionEntity> findAll(SearchCriteria searchCriteria, UUID userId) {
        var query = cBuilder.createQuery(TransactionEntity.class);
        var root = query.from(TransactionEntity.class);

        var conditions = new ArrayList<Predicate>();
        conditions.add(cBuilder.equal(root.get("userId"), userId));

        var creationDateRange = searchCriteria.creationDateRange();
        if (Objects.nonNull(creationDateRange)) {
            var property = root.<Instant>get("createdAt");
            var from = creationDateRange.from();
            var to = creationDateRange.to();
            if (Objects.nonNull(from) && Objects.nonNull(to)) {
                conditions.add(cBuilder.between(property, from, to));
            } else if (Objects.nonNull(from)) {
                conditions.add(cBuilder.greaterThanOrEqualTo(property, from));
            } else {
                conditions.add(cBuilder.lessThanOrEqualTo(property, to));
            }
        }

        query.select(root)
                .where(conditions)
                .orderBy(cBuilder.desc(root.get("createdAt")));

        var pageable = searchCriteria.pageable();

        var typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());

        var transactions = typedQuery.getResultList();

        var countQuery = cBuilder.createQuery(Long.class);
        var countRoot = countQuery.from(TransactionEntity.class);
        countQuery.select(cBuilder.count(countRoot))
                .where(cBuilder.equal(root.get("userId"), userId));

        var totalTransactions = entityManager.createQuery(countQuery).getSingleResult();
        return new PageImpl<>(transactions, pageable, totalTransactions);
    }

    public TransactionEntity findBy(String propertyName, Object propertyValue, UUID userId) {
        var query = cBuilder.createQuery(TransactionEntity.class);
        var root = query.from(TransactionEntity.class);
        query.select(root).where(
                cBuilder.equal(root.get("userId"), userId),
                cBuilder.equal(root.get(propertyName), propertyValue));

        return entityManager.createQuery(query).getSingleResult();
    }

    @Transactional
    public UUID save(TransactionEntity entity) {
        entityManager.persist(entity);
        return entity.getId();
    }
}
