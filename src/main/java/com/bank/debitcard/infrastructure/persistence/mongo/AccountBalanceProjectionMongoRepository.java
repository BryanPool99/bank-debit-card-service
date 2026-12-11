package com.bank.debitcard.infrastructure.persistence.mongo;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

/**
 * Reactive repository for the account-balance projection.
 */
public interface AccountBalanceProjectionMongoRepository
		extends ReactiveMongoRepository<AccountBalanceProjectionDocument, String> {
}
