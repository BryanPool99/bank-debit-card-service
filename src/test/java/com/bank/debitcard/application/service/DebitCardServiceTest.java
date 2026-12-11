package com.bank.debitcard.application.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bank.debitcard.application.exception.DebitCardRuleViolationException;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Verifies issuance, overdue rules, projected balances and purchase results.
 */
class DebitCardServiceTest {

	private DebitCardPersistencePort persistencePort;

	private DebitCardEventPublisherPort eventPublisherPort;

	private OverdueDebtProjectionPort overdueDebtProjectionPort;

	private AccountBalanceProjectionPort accountBalanceProjectionPort;

	private DebitCardService service;

	/**
	 * Creates fresh output-port test doubles for each test.
	 */
	@BeforeEach
	void setUp() {
		persistencePort = org.mockito.Mockito.mock(DebitCardPersistencePort.class);
		eventPublisherPort = org.mockito.Mockito.mock(DebitCardEventPublisherPort.class);
		overdueDebtProjectionPort = org.mockito.Mockito.mock(OverdueDebtProjectionPort.class);
		accountBalanceProjectionPort = org.mockito.Mockito.mock(AccountBalanceProjectionPort.class);
		when(overdueDebtProjectionPort.isOverdue(anyString())).thenReturn(Single.just(false));
		when(accountBalanceProjectionPort.findBalance(anyString())).thenReturn(Maybe.empty());
		when(eventPublisherPort.publishPurchase(any(CardMovement.class)))
				.thenReturn(Completable.complete());
		service = new DebitCardService(persistencePort, eventPublisherPort,
				overdueDebtProjectionPort, accountBalanceProjectionPort);
	}

	/**
	 * Issues cards for customers without overdue debt.
	 */
	@Test
	void createIssuesCard() {
		when(persistencePort.save(any(DebitCard.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

		service.create("customer-1", "account-1", "Ana")
				.test()
				.assertValue(card -> "customer-1".equals(card.customerId())
						&& card.status() == DebitCardStatus.ACTIVE)
				.assertComplete()
				.assertNoErrors();
	}

	/**
	 * Rejects issuance when the customer has overdue debt.
	 */
	@Test
	void createRejectsCustomerWithOverdueDebt() {
		when(overdueDebtProjectionPort.isOverdue("customer-1")).thenReturn(Single.just(true));

		service.create("customer-1", "account-1", "Ana")
				.test()
				.assertError(DebitCardRuleViolationException.class);

		verify(persistencePort, never()).save(any(DebitCard.class));
	}

	/**
	 * Registers a pending purchase, publishes it and includes the linked account.
	 */
	@Test
	void purchasePublishesPendingMovement() {
		DebitCard card = activeCard(new BigDecimal("100.00"));
		when(persistencePort.findById("card-1")).thenReturn(Maybe.just(card));
		when(accountBalanceProjectionPort.findBalance("account-1"))
				.thenReturn(Maybe.just(new BigDecimal("100.00")));
		when(persistencePort.save(any(DebitCard.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

		service.purchase("card-1", new BigDecimal("25.50"), "Market")
				.test()
				.assertValue(movement -> movement.status() == CardMovementStatus.PENDING
						&& "account-1".equals(movement.accountId())
						&& "customer-1".equals(movement.customerId()))
				.assertComplete()
				.assertNoErrors();

		verify(eventPublisherPort).publishPurchase(any(CardMovement.class));
	}

	/**
	 * Rejects purchases that exceed the locally projected balance.
	 */
	@Test
	void purchaseRejectsInsufficientProjectedBalance() {
		when(persistencePort.findById("card-1")).thenReturn(Maybe.just(activeCard(new BigDecimal("5.00"))));
		when(accountBalanceProjectionPort.findBalance("account-1"))
				.thenReturn(Maybe.just(new BigDecimal("5.00")));

		service.purchase("card-1", new BigDecimal("25.50"), "Market")
				.test()
				.assertError(DebitCardRuleViolationException.class);

		verify(eventPublisherPort, never()).publishPurchase(any(CardMovement.class));
	}

	/**
	 * Rejects purchases until the service has received an account balance projection.
	 */
	@Test
	void purchaseRejectsWhenBalanceProjectionIsMissing() {
		when(persistencePort.findById("card-1")).thenReturn(Maybe.just(activeCard(new BigDecimal("100"))));

		service.purchase("card-1", new BigDecimal("10.00"), "Market")
				.test()
				.assertError(DebitCardRuleViolationException.class);

		verify(eventPublisherPort, never()).publishPurchase(any(CardMovement.class));
	}

	/**
	 * Rejects purchases on cards that are not active.
	 */
	@Test
	void purchaseRejectsInactiveCard() {
		DebitCard blocked = new DebitCard("card-1", "customer-1", "account-1",
				"4000123456789012", "Ana", DebitCardStatus.BLOCKED, List.of());
		when(persistencePort.findById("card-1")).thenReturn(Maybe.just(blocked));

		service.purchase("card-1", new BigDecimal("10.00"), "Market")
				.test()
				.assertError(DebitCardRuleViolationException.class);
	}

	/**
	 * Updates the stored movement with the account-service result.
	 */
	@Test
	void applyPurchaseResultUpdatesMovement() {
		CardMovement movement = new CardMovement("movement-1", "card-1", "account-1", "customer-1",
				new BigDecimal("10.00"), "Market", CardMovementStatus.PENDING, null, Instant.now());
		DebitCard card = new DebitCard("card-1", "customer-1", "account-1", "4000123456789012",
				"Ana", DebitCardStatus.ACTIVE, List.of(movement));
		when(persistencePort.findById("card-1")).thenReturn(Maybe.just(card));
		when(persistencePort.save(any(DebitCard.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

		service.applyPurchaseResult("card-1", "movement-1", true, "APPROVED")
				.test()
				.assertValue(updated -> updated.movements().get(0).status() == CardMovementStatus.APPROVED)
				.assertComplete()
				.assertNoErrors();
	}

	/**
	 * Blocks existing cards when overdue debt is detected.
	 */
	@Test
	void applyOverdueStatusBlocksCards() {
		DebitCard card = activeCard(new BigDecimal("100.00"));
		when(overdueDebtProjectionPort.markOverdue("customer-1", "credit-1", "past due"))
				.thenReturn(Completable.complete());
		when(persistencePort.findByCustomer("customer-1")).thenReturn(Flowable.just(card));
		when(persistencePort.save(any(DebitCard.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

		service.applyOverdueStatus("customer-1", "credit-1", "DETECTED", "past due")
				.test()
				.assertComplete()
				.assertNoErrors();

		verify(persistencePort).save(org.mockito.ArgumentMatchers.argThat(
				saved -> saved.status() == DebitCardStatus.BLOCKED));
	}

	/**
	 * Keeps cards blocked when another credit remains overdue.
	 */
	@Test
	void applyOverdueClearedKeepsCardsBlockedForOtherOverdueCredit() {
		DebitCard card = new DebitCard("card-1", "customer-1", "account-1",
				"4000123456789012", "Ana", DebitCardStatus.BLOCKED, List.of());
		when(overdueDebtProjectionPort.clearOverdue("customer-1", "credit-1"))
				.thenReturn(Completable.complete());
		when(overdueDebtProjectionPort.isOverdue("customer-1")).thenReturn(Single.just(true));
		when(persistencePort.findByCustomer("customer-1")).thenReturn(Flowable.just(card));
		when(persistencePort.save(any(DebitCard.class)))
				.thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

		service.applyOverdueStatus("customer-1", "credit-1", "CLEARED", "paid")
				.test()
				.assertComplete()
				.assertNoErrors();

		verify(persistencePort).save(org.mockito.ArgumentMatchers.argThat(
				saved -> saved.status() == DebitCardStatus.BLOCKED));
	}

	/**
	 * Builds an active card with the supplied balance.
	 *
	 * @param balance unused projected balance marker
	 * @return active card
	 */
	private DebitCard activeCard(BigDecimal balance) {
		return new DebitCard("card-1", "customer-1", "account-1", "4000123456789012",
				"Ana", DebitCardStatus.ACTIVE, List.of());
	}
}
