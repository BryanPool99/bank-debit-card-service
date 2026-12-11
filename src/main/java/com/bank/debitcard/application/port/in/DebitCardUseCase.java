package com.bank.debitcard.application.port.in;

import com.bank.debitcard.domain.CardMovement;
import com.bank.debitcard.domain.DebitCard;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;

/**
 * Declares the debit-card operations exposed to inbound adapters.
 */
public interface DebitCardUseCase {

	/**
	 * Issues a debit card linked to an account.
	 *
	 * @param customerId owning customer identifier
	 * @param accountId linked account identifier
	 * @param holderName card holder name
	 * @return persisted card
	 */
	Single<DebitCard> create(String customerId, String accountId, String holderName);

	/**
	 * Finds a card by identifier.
	 *
	 * @param id card identifier
	 * @return matching card
	 */
	Single<DebitCard> findById(String id);

	/**
	 * Streams the cards owned by a customer.
	 *
	 * @param customerId customer identifier
	 * @return customer cards
	 */
	Flowable<DebitCard> findByCustomer(String customerId);

	/**
	 * Registers a pending purchase and publishes it for account charging.
	 *
	 * @param cardId card identifier
	 * @param amount purchase amount
	 * @param merchant merchant name
	 * @return the pending movement
	 */
	Single<CardMovement> purchase(String cardId, BigDecimal amount, String merchant);

	/**
	 * Streams the recent movements of a card.
	 *
	 * @param cardId card identifier
	 * @return card movements
	 */
	Flowable<CardMovement> findMovements(String cardId);

	/**
	 * Blocks a card manually.
	 *
	 * @param cardId card identifier
	 * @return blocked card
	 */
	Single<DebitCard> block(String cardId);

	/**
	 * Applies an overdue-debt transition to the customer projection and cards.
	 *
	 * @param customerId customer identifier
	 * @param creditId affected credit identifier
	 * @param status {@code DETECTED} or {@code CLEARED}
	 * @param reason human-readable justification
	 * @return completion signal
	 */
	Completable applyOverdueStatus(String customerId, String creditId, String status, String reason);

	/**
	 * Applies the purchase outcome published by the account service.
	 *
	 * @param cardId card identifier
	 * @param movementId movement identifier
	 * @param approved whether the account was charged
	 * @param reason approval marker or rejection reason
	 * @return updated card
	 */
	Single<DebitCard> applyPurchaseResult(String cardId, String movementId, boolean approved, String reason);
}
