package com.bank.debitcard.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a debit card and its latest movements.
 *
 * @param id persistence identifier
 * @param customerId owning customer identifier
 * @param accountId account linked to the card
 * @param cardNumber card number
 * @param holderName card holder name
 * @param status current card status
 * @param movements most recent movements
 */
public record DebitCard(
		String id,
		String customerId,
		String accountId,
		String cardNumber,
		String holderName,
		DebitCardStatus status,
		List<CardMovement> movements) {

	/**
	 * Maximum number of movements kept on the card document.
	 */
	private static final int MAX_MOVEMENTS = 10;

	/**
	 * Validates the card and defensively copies its movements.
	 */
	public DebitCard {
		movements = movements == null ? List.of() : List.copyOf(movements);
	}

	/**
	 * Returns a copy blocked for overdue debt.
	 *
	 * @return blocked card
	 */
	public DebitCard block() {
		return new DebitCard(id, customerId, accountId, cardNumber, holderName,
				DebitCardStatus.BLOCKED, movements);
	}

	/**
	 * Returns a copy reactivated after overdue debt is cleared.
	 *
	 * @return active card
	 */
	public DebitCard unblock() {
		return new DebitCard(id, customerId, accountId, cardNumber, holderName,
				DebitCardStatus.ACTIVE, movements);
	}

	/**
	 * Returns a copy with the movement prepended to the recent history.
	 *
	 * @param movement new movement
	 * @return updated card
	 */
	public DebitCard withMovement(CardMovement movement) {
		List<CardMovement> updated = new ArrayList<>();
		updated.add(movement);
		updated.addAll(movements);
		return new DebitCard(id, customerId, accountId, cardNumber, holderName, status,
				List.copyOf(updated.size() > MAX_MOVEMENTS ? updated.subList(0, MAX_MOVEMENTS) : updated));
	}

	/**
	 * Returns a copy with the supplied movement replacing the stored one.
	 *
	 * @param movement updated movement
	 * @return updated card
	 */
	public DebitCard replaceMovement(CardMovement movement) {
		List<CardMovement> updated = new ArrayList<>();
		for (CardMovement current : movements) {
			updated.add(current.id().equals(movement.id()) ? movement : current);
		}
		if (updated.stream().noneMatch(current -> current.id().equals(movement.id()))) {
			updated.add(movement);
		}
		return new DebitCard(id, customerId, accountId, cardNumber, holderName, status, updated);
	}
}
