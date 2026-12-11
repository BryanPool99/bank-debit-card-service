package com.bank.debitcard.application.port.out;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

/**
 * Maintains the local projection of customers with overdue credit debt.
 */
public interface OverdueDebtProjectionPort {

	/**
	 * Records an overdue credit for the customer.
	 *
	 * @param customerId customer identifier
	 * @param creditId overdue credit identifier
	 * @param reason human-readable justification
	 * @return completion signal
	 */
	Completable markOverdue(String customerId, String creditId, String reason);

	/**
	 * Removes an overdue credit from the customer projection.
	 *
	 * @param customerId customer identifier
	 * @param creditId cleared credit identifier
	 * @return completion signal
	 */
	Completable clearOverdue(String customerId, String creditId);

	/**
	 * Checks whether the customer currently has overdue debt.
	 *
	 * @param customerId customer identifier
	 * @return true when at least one credit is overdue
	 */
	Single<Boolean> isOverdue(String customerId);
}
