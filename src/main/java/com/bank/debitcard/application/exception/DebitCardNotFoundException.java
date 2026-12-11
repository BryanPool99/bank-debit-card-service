package com.bank.debitcard.application.exception;

/**
 * Signals that a requested debit card does not exist.
 */
public class DebitCardNotFoundException extends RuntimeException {

	/**
	 * Creates the exception for a card identifier.
	 *
	 * @param id card identifier
	 */
	public DebitCardNotFoundException(String id) {
		super("Debit card not found: " + id);
	}
}
