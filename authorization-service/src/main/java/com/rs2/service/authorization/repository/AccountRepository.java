package com.rs2.service.authorization.repository;

import com.rs2.service.authorization.model.entity.AccountEntity;
import com.rs2.service.core.database.query.DateRange;
import com.rs2.service.core.database.query.SearchCriteria;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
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
public class AccountRepository {

    private final Class<AccountEntity> entityClass = AccountEntity.class;

    @PersistenceContext
    private final EntityManager entityManager;

    private final CriteriaBuilder cBuilder;

    @Autowired
    public AccountRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
        this.cBuilder = entityManager.getCriteriaBuilder();
    }

    public Page<AccountEntity> findAll(SearchCriteria searchCriteria, boolean bypassActivation) {
        var conditions = new ArrayList<Predicate>();

        var accountsCriteriaQuery = cBuilder.createQuery(entityClass);
        var accountsCriteriaQueryRoot = accountsCriteriaQuery.from(entityClass);

        conditions.addAll(buildTrueBooleanPredicate(
                cBuilder, accountsCriteriaQueryRoot.get("activated"), bypassActivation
        ));

        var creationDateRange = searchCriteria.getCreationDateRange();
        if (Objects.nonNull(creationDateRange)) {
            conditions.addAll(buildDateRangePredicates(
                    cBuilder, accountsCriteriaQueryRoot.get("createdAt"), creationDateRange
            ));
        }

        accountsCriteriaQuery
                .select(accountsCriteriaQueryRoot)
                .where(conditions)
                .orderBy(cBuilder.asc(accountsCriteriaQueryRoot.get("username")));

        var pageable = searchCriteria.getPageable();
        var accounts = entityManager
                .createQuery(accountsCriteriaQuery)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();

        var accountsCountingCriteriaQuery = cBuilder.createQuery(Long.class);
        var accountsCountingCriteriaQueryRoot = accountsCountingCriteriaQuery.from(entityClass);

        accountsCountingCriteriaQuery
                .select(cBuilder.count(accountsCountingCriteriaQueryRoot))
                .where(conditions);
        var countedAccounts = entityManager
                .createQuery(accountsCountingCriteriaQuery)
                .getSingleResult();

        return new PageImpl<>(accounts, pageable, countedAccounts);
    }

    public AccountEntity findBy(String propertyName, Object propertyValue, boolean bypassActivation) {
        var criteriaQuery = cBuilder.createQuery(entityClass);
        var criteriaQueryRoot = criteriaQuery.from(entityClass);

        var where = new ArrayList<Predicate>();
        where.add(cBuilder.equal(criteriaQueryRoot.get(propertyName), propertyValue));
        where.addAll(buildTrueBooleanPredicate(cBuilder, criteriaQueryRoot.get("activated"), bypassActivation));

        criteriaQuery.select(criteriaQueryRoot).where(where);

        return entityManager.createQuery(criteriaQuery).getSingleResult();
    }

    @Transactional
    public UUID save(AccountEntity entity) {
        entityManager.persist(entity);
        return entity.getId();
    }

    @Transactional
    public Boolean removeBy(String propertyName, Object propertyValue) {
        var criteriaDelete = cBuilder.createCriteriaDelete(entityClass);
        var criteriaDeleteRoot = criteriaDelete.from(entityClass);

        criteriaDelete.where(cBuilder.equal(criteriaDeleteRoot.get(propertyName), propertyValue));
        return entityManager.createQuery(criteriaDelete).executeUpdate() > 0;
    }

    private List<Predicate> buildTrueBooleanPredicate(
            CriteriaBuilder cBuilder, Path<Boolean> property, boolean bypassActivation) {
        return bypassActivation ? List.of() : List.of(cBuilder.isTrue(property));
    }

    private List<Predicate> buildDateRangePredicates(
            CriteriaBuilder cBuilder, Path<Instant> property, DateRange dateRange) {
        var conditions = new ArrayList<Predicate>();

        var from = dateRange.from();
        var to = dateRange.to();
        if (Objects.nonNull(from) && Objects.nonNull(to)) {
            conditions.add(cBuilder.between(property, from, to));
        } else if (Objects.nonNull(from)) {
            conditions.add(cBuilder.greaterThanOrEqualTo(property, from));
        } else {
            conditions.add(cBuilder.lessThanOrEqualTo(property, to));
        }

        return conditions;
    }
}
