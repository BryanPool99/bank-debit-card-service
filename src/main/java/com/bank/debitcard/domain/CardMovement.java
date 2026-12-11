package com.bank.debitcard.domain;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Represents a single debit-card purchase.
 *
 * @param id movement identifier
 * @param cardId debit card identifier
 * @param accountId account linked to the card
 * @param customerId owning customer identifier
 * @param amount purchase amount
 * @param merchant merchant name
 * @param status current purchase status
 * @param rejectionReason reason supplied when the purchase is rejected
 * @param occurredAt purchase timestamp
 */
public record CardMovement(
		String id,
		String cardId,
		String accountId,
		String customerId,
		BigDecimal amount,
		String merchant,
		CardMovementStatus status,
		String rejectionReason,
		Instant occurredAt) {

	/**
	 * Returns a copy carrying the outcome reported by the account service.
	 *
	 * @param approved whether the purchase was charged
	 * @param reason approval marker or rejection reason
	 * @return updated movement
	 */
	public CardMovement withResult(boolean approved, String reason) {
		return new CardMovement(id, cardId, accountId, customerId, amount, merchant,
				approved ? CardMovementStatus.APPROVED : CardMovementStatus.REJECTED,
				approved ? null : reason, occurredAt);
	}
}
