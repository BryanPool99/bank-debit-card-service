package com.bank.debitcard.infrastructure.kafka;

public record OverdueDebtEvent(String customerId, String creditId, String reason) {
}
