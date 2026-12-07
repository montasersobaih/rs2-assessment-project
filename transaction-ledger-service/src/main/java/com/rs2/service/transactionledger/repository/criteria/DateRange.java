package com.rs2.service.transactionledger.repository.criteria;

import java.time.Instant;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

public record DateRange(Instant from, Instant to) {}
