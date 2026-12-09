package com.bank.debitcard.infrastructure.persistence.mongo;

import com.bank.debitcard.application.port.out.AccountBalanceProjectionPort;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Implements the account-balance projection with reactive MongoDB.
 */
@Repository
@RequiredArgsConstructor
public class AccountBalanceProjectionAdapter implements AccountBalanceProjectionPort {

	private final AccountBalanceProjectionMongoRepository repository;

	/**
	 * Stores the latest balance for an account.
	 *
	 * @param accountId account identifier
	 * @param customerId owning customer identifier
	 * @param balance latest known balance
	 * @return completion signal
	 */
	@Override
	public Completable updateBalance(String accountId, String customerId, BigDecimal balance) {
		AccountBalanceProjectionDocument document = new AccountBalanceProjectionDocument(
				accountId, customerId, balance, Instant.now());
		return Completable.fromPublisher(repository.save(document).then());
	}

	/**
	 * Finds the latest known balance for an account.
	 *
	 * @param accountId account identifier
	 * @return projected balance when known
	 */
	@Override
	public Maybe<BigDecimal> findBalance(String accountId) {
		return Maybe.fromPublisher(repository.findById(accountId)
				.map(AccountBalanceProjectionDocument::getBalance));
	}
}
