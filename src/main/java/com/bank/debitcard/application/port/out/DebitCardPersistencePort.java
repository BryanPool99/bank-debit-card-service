package com.bank.debitcard.application.port.out;

import com.bank.debitcard.domain.DebitCard;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;

public interface DebitCardPersistencePort {

	Single<DebitCard> save(DebitCard card);

	Maybe<DebitCard> findById(String id);

	Flowable<DebitCard> findByCustomer(String customerId);
}
