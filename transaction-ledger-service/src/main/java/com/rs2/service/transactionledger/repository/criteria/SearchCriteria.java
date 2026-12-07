package com.rs2.service.transactionledger.repository.criteria;


import org.springframework.data.domain.Pageable;

public record SearchCriteria(
        DateRange creationDateRange,
        Pageable pageable
) {

    public SearchCriteria(DateRange creationDateRange) {
        this(creationDateRange, null);
    }

    public SearchCriteria(Pageable pageable) {
        this(null, pageable);
    }
}