package com.bank.debitcard.domain;

/**
 * Lifecycle status of a card movement.
 */
public enum CardMovementStatus {

	/**
	 * The purchase was published and is awaiting the account-service result.
	 */
	PENDING,

	/**
	 * The linked account was charged successfully.
	 */
	APPROVED,

	/**
	 * The purchase was rejected by the account-service.
	 */
	REJECTED
}
