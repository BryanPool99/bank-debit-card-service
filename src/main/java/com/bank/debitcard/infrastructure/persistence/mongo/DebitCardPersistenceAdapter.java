package com.bank.debitcard.infrastructure.persistence.mongo;

import com.bank.debitcard.application.port.out.DebitCardPersistencePort;
import com.bank.debitcard.domain.DebitCard;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DebitCardPersistenceAdapter implements DebitCardPersistencePort {

	private final DebitCardMongoRepository repository;

	@Override
	public Single<DebitCard> save(DebitCard card) {
		DebitCardDocument document = new DebitCardDocument(card.id(), card.customerId(), card.accountId(),
				card.cardNumber(), card.holderName(), card.status(), card.movements());
		return Single.fromPublisher(repository.save(document))
				.map(this::toDomain);
	}

	@Override
	public Maybe<DebitCard> findById(String id) {
		return Maybe.fromPublisher(repository.findById(id)).map(this::toDomain);
	}

	@Override
	public Flowable<DebitCard> findByCustomer(String customerId) {
		return Flowable.fromPublisher(repository.findByCustomerId(customerId)).map(this::toDomain);
	}

	private DebitCard toDomain(DebitCardDocument document) {
		return new DebitCard(document.getId(), document.getCustomerId(), document.getAccountId(),
				document.getCardNumber(), document.getHolderName(), document.getStatus(),
				document.getMovements());
	}
}
