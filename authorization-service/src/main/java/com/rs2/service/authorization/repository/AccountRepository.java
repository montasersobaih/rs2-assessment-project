package com.rs2.service.authorization.repository;

import com.rs2.service.authorization.model.entity.AccountEntity;
import com.rs2.service.authorization.repository.criteria.AccountSearchCriteria;
import com.rs2.service.core.exception.technical.TechnicalException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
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
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 04-12-2026
 * @since 1.0.0
 */

@Repository
public class AccountRepository {

    @PersistenceContext
    private final EntityManager entityManager;

    private final CriteriaBuilder cBuilder;

    @Autowired
    public AccountRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
        this.cBuilder = entityManager.getCriteriaBuilder();
    }

    public Page<AccountEntity> findAll(AccountSearchCriteria searchCriteria, boolean bypassActivation) {
        var query = cBuilder.createQuery(AccountEntity.class);
        var root = query.from(AccountEntity.class);

        var conditions = new ArrayList<Predicate>();

        if (!bypassActivation) {
            conditions.add(cBuilder.isTrue(root.get("activated")));
        }

        var creationDateRange = searchCriteria.creationDateRange();
        if (Objects.nonNull(creationDateRange)) {
            var property = root.<Instant>get("createdAt");
            var from = creationDateRange.from();
            var to = creationDateRange.to();
            if(Objects.nonNull(from) && Objects.nonNull(to)) {
                conditions.add(cBuilder.between(property, from, to));
            } else if (Objects.nonNull(from)) {
                conditions.add(cBuilder.greaterThanOrEqualTo(property, from));
            } else {
                conditions.add(cBuilder.lessThanOrEqualTo(property, to));
            }
        }

        query.select(root)
                .where(conditions)
                .orderBy(cBuilder.asc(root.get("username")));

        var pageable = searchCriteria.pageable();

        var typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());

        var accounts = typedQuery.getResultList();
        var totalPages = entityManager.createQuery("SELECT COUNT(a) FROM account a", Integer.class).getSingleResult();
        return new PageImpl<>(accounts, pageable, totalPages);
    }

    public AccountEntity findBy(String propertyName, String propertyValue, boolean bypassActivation) {
        try {
            var query = cBuilder.createQuery(AccountEntity.class);
            var root = query.from(AccountEntity.class);

            var where = new ArrayList<Predicate>();
            where.add(cBuilder.equal(root.get(propertyName), propertyValue));

            if (!bypassActivation) {
                where.add(cBuilder.isTrue(root.get("activated")));
            }

            query.select(root).where(where);

            return entityManager.createQuery(query).getSingleResult();
        } catch (PersistenceException exception) {
            throw new TechnicalException(exception);
        }
    }

    @Transactional
    public UUID save(AccountEntity entity) {
        entityManager.persist(entity);
        return entity.getId();
    }

    @Transactional
    public Boolean removeBy(String propertyName, String propertyValue) {
        var cDelete = cBuilder.createCriteriaDelete(AccountEntity.class);
        var root = cDelete.from(AccountEntity.class);

        cDelete.where(cBuilder.equal(root.get(propertyName), propertyValue));
        return entityManager.createQuery(cDelete).executeUpdate() > 0;
    }
}
