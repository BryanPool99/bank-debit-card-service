package com.bank.debitcard.infrastructure.persistence.mongo;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

/**
 * Reactive repository for the overdue-debt customer projection.
 */
public interface OverdueDebtProjectionMongoRepository
		extends ReactiveMongoRepository<OverdueDebtProjectionDocument, String> {
}
