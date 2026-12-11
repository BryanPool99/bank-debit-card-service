package com.bank.debitcard.application.exception;

/**
 * Signals that a debit-card operation violates a business rule.
 */
public class DebitCardRuleViolationException extends RuntimeException {

	/**
	 * Creates the exception with a human-readable reason.
	 *
	 * @param message rule violation description
	 */
	public DebitCardRuleViolationException(String message) {
		super(message);
	}
}
