package com.bank.debitcard.infrastructure.kafka;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Balance update emitted by the account service.
 *
 * @param eventId unique event identifier
 * @param accountId account identifier
 * @param customerId owning customer identifier
 * @param previousBalance balance before the change
 * @param balance balance after the change
 * @param reason change reason
 * @param occurredAt change timestamp
 */
public record AccountBalanceUpdatedEvent(
		String eventId,
		String accountId,
		String customerId,
		BigDecimal previousBalance,
		BigDecimal balance,
		String reason,
		Instant occurredAt) {
}
