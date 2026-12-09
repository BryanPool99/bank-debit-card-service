package com.bank.debitcard.application.port.out;

import com.bank.debitcard.domain.CardMovement;

/**
 * Publishes debit-card events consumed by other microservices.
 */
public interface DebitCardEventPublisherPort {

	/**
	 * Publishes a pending card purchase for the account service.
	 *
	 * @param movement pending movement
	 */
	void publishPurchase(CardMovement movement);
}
