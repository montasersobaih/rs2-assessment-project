package com.rs2.service.authorization.repository;

import com.rs2.service.authorization.model.entity.AccountEntity;
import com.rs2.service.core.exception.technical.TechnicalException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.transaction.Transactional;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.UUID;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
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

    public Page<AccountEntity> findAll(Pageable pageable) {
        var query = cBuilder.createQuery(AccountEntity.class);
        var root = query.from(AccountEntity.class);
        query.select(root)
                .where(cBuilder.isTrue(root.get("activated")))
                .orderBy(cBuilder.asc(root.get("username")));

        var typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());

        var accounts = typedQuery.getResultList();
        var totalPages = entityManager.createQuery("SELECT COUNT(a) FROM account a", Integer.class).getSingleResult();
        return new PageImpl<>(accounts, pageable, totalPages);
    }

    public AccountEntity findById(UUID id) {
        try {
            var query = cBuilder.createQuery(AccountEntity.class);
            var root = query.from(AccountEntity.class);
            query.select(root).where(
                    cBuilder.isTrue(root.get("activated")),
                    cBuilder.equal(root.get("id"), id)
            );

            return entityManager.createQuery(query).getSingleResult();
        } catch (PersistenceException exception) {
            throw new TechnicalException(exception);
        }
    }

    public AccountEntity findByUsername(String username) {
        try {
            var query = cBuilder.createQuery(AccountEntity.class);
            var root = query.from(AccountEntity.class);
            query.select(root).where(
                    cBuilder.isTrue(root.get("activated")),
                    cBuilder.equal(root.get("username"), username)
            );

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
}
