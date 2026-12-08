package com.bank.debitcard.domain;

import java.util.List;

public record DebitCard(
		String id,
		String customerId,
		String accountId,
		String cardNumber,
		String holderName,
		DebitCardStatus status,
		List<CardMovement> movements) {

	public DebitCard block() {
		return new DebitCard(id, customerId, accountId, cardNumber, holderName,
				DebitCardStatus.BLOCKED, movements);
	}

	public DebitCard withMovement(CardMovement movement) {
		return new DebitCard(id, customerId, accountId, cardNumber, holderName, status,
				List.of(movement).size() == 0 ? movements : prepend(movement));
	}

	private List<CardMovement> prepend(CardMovement movement) {
		java.util.ArrayList<CardMovement> updated = new java.util.ArrayList<>();
		updated.add(movement);
		updated.addAll(movements == null ? List.of() : movements);
		return List.copyOf(updated.size() > 10 ? updated.subList(0, 10) : updated);
	}
}
