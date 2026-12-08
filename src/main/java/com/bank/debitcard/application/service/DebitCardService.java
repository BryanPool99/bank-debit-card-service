package com.bank.debitcard.application.service;

import com.bank.debitcard.application.port.in.DebitCardUseCase;
import com.bank.debitcard.application.port.out.DebitCardEventPublisherPort;
import com.bank.debitcard.application.port.out.DebitCardPersistencePort;
import com.bank.debitcard.domain.CardMovement;
import com.bank.debitcard.domain.DebitCard;
import com.bank.debitcard.domain.DebitCardStatus;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DebitCardService implements DebitCardUseCase {

	private final DebitCardPersistencePort persistencePort;
	private final DebitCardEventPublisherPort eventPublisherPort;

	@Override
	public Single<DebitCard> create(String customerId, String accountId, String holderName) {
		if (customerId == null || customerId.isBlank()
				|| accountId == null || accountId.isBlank()
				|| holderName == null || holderName.isBlank()) {
			return Single.error(new IllegalArgumentException("Debit card fields are required"));
		}
		String cardNumber = "4000" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
		DebitCard card = new DebitCard(null, customerId, accountId, cardNumber, holderName,
				DebitCardStatus.ACTIVE, List.of());
		return persistencePort.save(card);
	}

	@Override
	public Single<DebitCard> findById(String id) {
		return persistencePort.findById(id)
				.switchIfEmpty(Maybe.error(new IllegalArgumentException("Debit card not found: " + id)))
				.toSingle();
	}

	@Override
	public Flowable<DebitCard> findByCustomer(String customerId) {
		return persistencePort.findByCustomer(customerId);
	}

	@Override
	public Single<CardMovement> purchase(String cardId, BigDecimal amount, String merchant) {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			return Single.error(new IllegalArgumentException("Purchase amount must be positive"));
		}
		return findById(cardId)
				.flatMap(card -> {
					if (card.status() != DebitCardStatus.ACTIVE) {
						return Single.error(new IllegalStateException("Debit card is not active"));
					}
					CardMovement movement = new CardMovement(UUID.randomUUID().toString(), cardId,
							amount, merchant, Instant.now());
					DebitCard updated = card.withMovement(movement);
					return persistencePort.save(updated)
							.map(saved -> new CardMovement(movement.id(), saved.id(), amount, merchant, movement.occurredAt()))
							.doOnSuccess(eventPublisherPort::publishPurchase);
				});
	}

	@Override
	public Flowable<CardMovement> findMovements(String cardId) {
		return findById(cardId).flatMapPublisher(card -> Flowable.fromIterable(
				card.movements() == null ? List.of() : card.movements()));
	}

	@Override
	public Single<DebitCard> block(String cardId) {
		return findById(cardId)
				.map(DebitCard::block)
				.flatMap(persistencePort::save);
	}
}
