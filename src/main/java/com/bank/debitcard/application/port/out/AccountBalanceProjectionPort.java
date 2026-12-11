package com.bank.debitcard.application.port.out;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import java.math.BigDecimal;

/**
 * Maintains the local projection of account balances used to validate purchases.
 */
public interface AccountBalanceProjectionPort {

	/**
	 * Stores the latest known balance for an account.
	 *
	 * @param accountId account identifier
	 * @param customerId owning customer identifier
	 * @param balance latest known balance
	 * @return completion signal
	 */
	Completable updateBalance(String accountId, String customerId, BigDecimal balance);

	/**
	 * Finds the latest known balance for an account.
	 *
	 * @param accountId account identifier
	 * @return projected balance when known
	 */
	Maybe<BigDecimal> findBalance(String accountId);
}
