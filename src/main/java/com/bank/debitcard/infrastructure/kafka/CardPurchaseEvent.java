package com.bank.debitcard.infrastructure.kafka;

import java.math.BigDecimal;
import java.time.Instant;

public record CardPurchaseEvent(
		String movementId,
		String cardId,
		BigDecimal amount,
		String merchant,
		Instant occurredAt) {
}
