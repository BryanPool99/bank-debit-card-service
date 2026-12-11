package com.bank.debitcard.infrastructure.kafka;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Purchase result emitted by the account service.
 *
 * @param movementId movement identifier
 * @param cardId debit card identifier
 * @param accountId account identifier
 * @param approved whether the purchase was charged
 * @param balance account balance after processing
 * @param reason approval marker or rejection reason
 * @param occurredAt processing timestamp
 */
public record PurchaseResultEvent(
		String movementId,
		String cardId,
		String accountId,
		boolean approved,
		BigDecimal balance,
		String reason,
		Instant occurredAt) {
}
