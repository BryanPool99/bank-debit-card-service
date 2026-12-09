package com.bank.debitcard.infrastructure.kafka;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Overdue-debt event emitted by the credit service.
 *
 * @param eventId unique event identifier
 * @param customerId owning customer identifier
 * @param creditId affected credit identifier
 * @param status {@code DETECTED} or {@code CLEARED}
 * @param outstandingDebt debt amount at the time of the transition
 * @param dueDate due date that triggered the transition
 * @param reason human-readable justification
 * @param occurredAt transition timestamp
 */
public record OverdueDebtEvent(
		String eventId,
		String customerId,
		String creditId,
		String status,
		BigDecimal outstandingDebt,
		java.time.LocalDate dueDate,
		String reason,
		Instant occurredAt) {
}
