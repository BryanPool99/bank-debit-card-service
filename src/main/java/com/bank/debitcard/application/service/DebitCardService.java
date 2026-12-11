package com.bank.debitcard.application.service;

import com.bank.debitcard.application.exception.DebitCardNotFoundException;
import com.bank.debitcard.application.exception.DebitCardRuleViolationException;
import com.bank.debitcard.application.port.in.DebitCardUseCase;
import com.bank.debitcard.application.port.out.AccountBalanceProjectionPort;
import com.bank.debitcard.application.port.out.DebitCardEventPublisherPort;
import com.bank.debitcard.application.port.out.DebitCardPersistencePort;
import com.bank.debitcard.application.port.out.OverdueDebtProjectionPort;
import com.bank.debitcard.domain.CardMovement;
import com.bank.debitcard.domain.CardMovementStatus;
import com.bank.debitcard.domain.DebitCard;
import com.bank.debitcard.domain.DebitCardStatus;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Implements debit-card use cases with local projections and Kafka events.
 */
@Service
@RequiredArgsConstructor
public class DebitCardService implements DebitCardUseCase {

	private static final Logger log = LoggerFactory.getLogger(DebitCardService.class);

	private final DebitCardPersistencePort persistencePort;

	private final DebitCardEventPublisherPort eventPublisherPort;

	private final OverdueDebtProjectionPort overdueDebtProjectionPort;

	private final AccountBalanceProjectionPort accountBalanceProjectionPort;

	/**
	 * Issues a card unless the customer currently has overdue debt.
	 *
	 * @param customerId owning customer identifier
	 * @param accountId linked account identifier
	 * @param holderName card holder name
	 * @return persisted card
	 */
	@Override
	public Single<DebitCard> create(String customerId, String accountId, String holderName) {
		if (customerId == null || customerId.isBlank()
				|| accountId == null || accountId.isBlank()
				|| holderName == null || holderName.isBlank()) {
			return Single.error(new DebitCardRuleViolationException("Debit card fields are required"));
		}
		return overdueDebtProjectionPort.isOverdue(customerId)
				.flatMap(overdue -> overdue
						? Single.<DebitCard>error(new DebitCardRuleViolationException(
								"Customer has overdue debt and cannot receive new debit cards"))
						: saveNewCard(customerId, accountId, holderName))
				.doOnSuccess(card -> log.info("Issued debit card id={} customerId={}", card.id(), customerId));
	}

	/**
	 * Finds a card or signals that it does not exist.
	 *
	 * @param id card identifier
	 * @return matching card
	 */
	@Override
	public Single<DebitCard> findById(String id) {
		return persistencePort.findById(id)
				.switchIfEmpty(Maybe.error(new DebitCardNotFoundException(id)))
				.toSingle();
	}

	/**
	 * Streams the cards owned by a customer.
	 *
	 * @param customerId customer identifier
	 * @return customer cards
	 */
	@Override
	public Flowable<DebitCard> findByCustomer(String customerId) {
		return persistencePort.findByCustomer(customerId);
	}

	/**
	 * Validates the card, overdue state and projected balance before publishing a purchase.
	 *
	 * @param cardId card identifier
	 * @param amount purchase amount
	 * @param merchant merchant name
	 * @return the pending movement
	 */
	@Override
	public Single<CardMovement> purchase(String cardId, BigDecimal amount, String merchant) {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			return Single.error(new DebitCardRuleViolationException("Purchase amount must be positive"));
		}
		return findById(cardId)
				.flatMap(card -> validatePurchase(card, amount)
						.andThen(Single.defer(() -> registerMovement(card, amount, merchant))));
	}

	/**
	 * Streams the recent movements of a card.
	 *
	 * @param cardId card identifier
	 * @return card movements
	 */
	@Override
	public Flowable<CardMovement> findMovements(String cardId) {
		return findById(cardId).flatMapPublisher(card -> Flowable.fromIterable(card.movements()));
	}

	/**
	 * Blocks a card manually.
	 *
	 * @param cardId card identifier
	 * @return blocked card
	 */
	@Override
	public Single<DebitCard> block(String cardId) {
		return findById(cardId)
				.map(DebitCard::block)
				.flatMap(persistencePort::save);
	}

	/**
	 * Applies an overdue-debt transition to the projection and customer cards.
	 *
	 * @param customerId customer identifier
	 * @param creditId affected credit identifier
	 * @param status {@code DETECTED} or {@code CLEARED}
	 * @param reason human-readable justification
	 * @return completion signal
	 */
	@Override
	public Completable applyOverdueStatus(String customerId, String creditId, String status, String reason) {
		if (customerId == null || customerId.isBlank() || creditId == null || creditId.isBlank()) {
			return Completable.error(new DebitCardRuleViolationException(
					"Customer and credit identifiers are required"));
		}
		if ("DETECTED".equalsIgnoreCase(status)) {
			return overdueDebtProjectionPort.markOverdue(customerId, creditId, reason)
					.andThen(updateCustomerCards(customerId, true))
					.doOnComplete(() -> log.info("Blocked debit cards for overdue credit {}", creditId));
		}
		if ("CLEARED".equalsIgnoreCase(status)) {
			return overdueDebtProjectionPort.clearOverdue(customerId, creditId)
					.andThen(overdueDebtProjectionPort.isOverdue(customerId)
							.flatMapCompletable(overdue -> updateCustomerCards(customerId, overdue)))
					.doOnComplete(() -> log.info("Cleared overdue credit {} for customer {}", creditId, customerId));
		}
		return Completable.error(new DebitCardRuleViolationException(
				"Unsupported overdue debt status: " + status));
	}

	/**
	 * Applies the purchase outcome published by the account service.
	 *
	 * @param cardId card identifier
	 * @param movementId movement identifier
	 * @param approved whether the account was charged
	 * @param reason approval marker or rejection reason
	 * @return updated card
	 */
	@Override
	public Single<DebitCard> applyPurchaseResult(
			String cardId, String movementId, boolean approved, String reason) {
		if (cardId == null || cardId.isBlank() || movementId == null || movementId.isBlank()) {
			return Single.error(new DebitCardRuleViolationException(
					"Card and movement identifiers are required"));
		}
		return findById(cardId)
				.flatMap(card -> card.movements().stream()
						.filter(movement -> movement.id().equals(movementId))
						.findFirst()
						.map(movement -> persistencePort.save(card.replaceMovement(
								movement.withResult(approved, reason))))
						.orElseGet(() -> Single.error(new DebitCardRuleViolationException(
								"Movement not found on card: " + movementId))))
				.doOnSuccess(card -> log.info("Applied purchase result movementId={} approved={}",
						movementId, approved));
	}

	/**
	 * Persists a newly issued active card.
	 *
	 * @param customerId owning customer identifier
	 * @param accountId linked account identifier
	 * @param holderName card holder name
	 * @return persisted card
	 */
	private Single<DebitCard> saveNewCard(String customerId, String accountId, String holderName) {
		String cardNumber = "4000" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
		DebitCard card = new DebitCard(null, customerId, accountId, cardNumber, holderName,
				DebitCardStatus.ACTIVE, List.of());
		return persistencePort.save(card);
	}

	/**
	 * Enforces card status, overdue state and projected balance rules.
	 *
	 * @param card card being charged
	 * @param amount purchase amount
	 * @return completion signal or a business-rule error
	 */
	private Completable validatePurchase(DebitCard card, BigDecimal amount) {
		if (card.status() != DebitCardStatus.ACTIVE) {
			return Completable.error(new DebitCardRuleViolationException("Debit card is not active"));
		}
		return overdueDebtProjectionPort.isOverdue(card.customerId())
				.flatMapCompletable(overdue -> overdue
						? Completable.error(new DebitCardRuleViolationException(
								"Customer has overdue debt and cannot use debit cards"))
						: validateProjectedBalance(card, amount));
	}

	/**
	 * Rejects purchases that exceed the locally projected account balance.
	 *
	 * @param card card being charged
	 * @param amount purchase amount
	 * @return completion signal or a business-rule error
	 */
	private Completable validateProjectedBalance(DebitCard card, BigDecimal amount) {
		return accountBalanceProjectionPort.findBalance(card.accountId())
				.switchIfEmpty(Maybe.error(new DebitCardRuleViolationException(
						"Account balance projection is not available")))
				.flatMapCompletable(balance -> balance.compareTo(amount) < 0
						? Completable.error(new DebitCardRuleViolationException("Insufficient funds"))
						: Completable.complete());
	}

	/**
	 * Stores a pending movement and publishes it for account charging.
	 *
	 * @param card card being charged
	 * @param amount purchase amount
	 * @param merchant merchant name
	 * @return the pending movement
	 */
	private Single<CardMovement> registerMovement(DebitCard card, BigDecimal amount, String merchant) {
		CardMovement movement = new CardMovement(UUID.randomUUID().toString(), card.id(), card.accountId(),
				card.customerId(), amount, merchant, CardMovementStatus.PENDING, null, Instant.now());
		return persistencePort.save(card.withMovement(movement))
				.flatMap(saved -> eventPublisherPort.publishPurchase(movement)
						.andThen(Single.just(movement)));
	}

	/**
	 * Blocks or unblocks every card owned by a customer.
	 *
	 * @param customerId customer identifier
	 * @param block true to block, false to unblock
	 * @return completion signal
	 */
	private Completable updateCustomerCards(String customerId, boolean block) {
		return persistencePort.findByCustomer(customerId)
				.flatMapSingle(card -> persistencePort.save(block ? card.block() : card.unblock()))
				.ignoreElements();
	}
}
