package com.rs2.service.authorization.scheduler;

import com.rs2.service.authorization.model.entity.TokenEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 12-12-2026
 * @since 1.0.0
 */

@Component
public class TokenCleanupScheduler {

    private final Logger log = LoggerFactory.getLogger(TokenCleanupScheduler.class);

    @PersistenceContext
    private EntityManager entityManager;

    // Must implement shedlock to guarantee that only one scheduled component
    // run in case of scaling the service horizontally
    @Scheduled(cron = "0 */5 * * * *", zone = "UTC")
    @Transactional
    void cleaningUpExpiredTokens() {
        log.info("----------{Token cleanup scheduled task has run}----------");
        var cBuilder = entityManager.getCriteriaBuilder();

        var criteriaDelete = cBuilder.createCriteriaDelete(TokenEntity.class);
        var criteriaDeleteRoot = criteriaDelete.from(TokenEntity.class);
        var conditionalProperty = criteriaDeleteRoot.<Instant>get("expiresAt");
        criteriaDelete.where(cBuilder.lessThanOrEqualTo(conditionalProperty, Instant.now()));
        entityManager.createQuery(criteriaDelete).executeUpdate();
    }
}
