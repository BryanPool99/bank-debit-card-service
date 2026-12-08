package com.bank.debitcard.application.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bank.debitcard.application.port.out.DebitCardEventPublisherPort;
import com.bank.debitcard.application.port.out.DebitCardPersistencePort;
import com.bank.debitcard.domain.CardMovement;
import com.bank.debitcard.domain.DebitCard;
import com.bank.debitcard.domain.DebitCardStatus;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DebitCardServiceTest {

	@Mock
	private DebitCardPersistencePort persistencePort;

	@Mock
	private DebitCardEventPublisherPort eventPublisherPort;

	@Test
	void createAndPurchaseDebitCard() {
		DebitCard card = new DebitCard("card-1", "customer-1", "account-1",
				"4000123456789012", "Ana", DebitCardStatus.ACTIVE, List.of());
		when(persistencePort.save(any(DebitCard.class))).thenReturn(Single.just(card));
		DebitCardService service = new DebitCardService(persistencePort, eventPublisherPort);

		service.create("customer-1", "account-1", "Ana")
				.test()
				.assertValue(created -> "customer-1".equals(created.customerId()));

		when(persistencePort.findById("card-1")).thenReturn(Maybe.just(card));
		DebitCard afterPurchase = new DebitCard("card-1", "customer-1", "account-1",
				"4000123456789012", "Ana", DebitCardStatus.ACTIVE, List.of());
		when(persistencePort.save(any(DebitCard.class))).thenReturn(Single.just(afterPurchase));

		service.purchase("card-1", new BigDecimal("25.50"), "Market")
				.test()
				.assertComplete();

		verify(eventPublisherPort).publishPurchase(any(CardMovement.class));
	}
}
