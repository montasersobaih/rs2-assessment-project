package com.rs2.service.authorization.repository.criteria;


import org.springframework.data.domain.Pageable;

public record AccountSearchCriteria(
        DateRange creationDateRange,
        Pageable pageable
) {

    public AccountSearchCriteria(DateRange creationDateRange) {
        this(creationDateRange, null);
    }

    public AccountSearchCriteria(Pageable pageable) {
        this(null, pageable);
    }
}