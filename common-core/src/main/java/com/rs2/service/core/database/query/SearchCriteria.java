package com.rs2.service.core.database.query;

import org.springframework.data.domain.Pageable;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 10-12-2026
 * @since 1.0.0
 */

public class SearchCriteria {

    private final DateRange creationDateRange;

    private final Pageable pageable;

    public SearchCriteria(DateRange creationDateRange) {
        this(creationDateRange, null);
    }

    public SearchCriteria(Pageable pageable) {
        this(null, pageable);
    }

    public SearchCriteria(DateRange creationDateRange, Pageable pageable) {
        this.creationDateRange = creationDateRange;
        this.pageable = pageable;
    }

    public DateRange getCreationDateRange() {
        return creationDateRange;
    }

    public Pageable getPageable() {
        return pageable;
    }
}
