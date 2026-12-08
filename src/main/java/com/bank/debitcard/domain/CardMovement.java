package com.bank.debitcard.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record CardMovement(String id, String cardId, BigDecimal amount, String merchant, Instant occurredAt) {
}
