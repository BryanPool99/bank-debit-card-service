package com.bank.debitcard.application.port.in;

import com.bank.debitcard.domain.CardMovement;
import com.bank.debitcard.domain.DebitCard;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;

public interface DebitCardUseCase {

	Single<DebitCard> create(String customerId, String accountId, String holderName);

	Single<DebitCard> findById(String id);

	Flowable<DebitCard> findByCustomer(String customerId);

	Single<CardMovement> purchase(String cardId, BigDecimal amount, String merchant);

	Flowable<CardMovement> findMovements(String cardId);

	Single<DebitCard> block(String cardId);
}
