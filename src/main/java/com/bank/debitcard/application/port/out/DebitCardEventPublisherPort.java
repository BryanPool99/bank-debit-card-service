package com.bank.debitcard.application.port.out;

import com.bank.debitcard.domain.CardMovement;

public interface DebitCardEventPublisherPort {

	void publishPurchase(CardMovement movement);
}
