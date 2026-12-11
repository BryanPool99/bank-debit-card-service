package com.bank.debitcard.infrastructure.kafka;

import com.bank.debitcard.application.port.out.DebitCardEventPublisherPort;
import com.bank.debitcard.domain.CardMovement;
import io.reactivex.rxjava3.core.Completable;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes debit-card purchase events to Kafka.
 */
@Component
public class KafkaDebitCardEventPublisher implements DebitCardEventPublisherPort {

	private final KafkaTemplate<String, Object> kafkaTemplate;

	private final String purchaseTopic;

	/**
	 * Creates the publisher with the configured topic.
	 *
	 * @param kafkaTemplate Kafka template
	 * @param purchaseTopic card-purchase topic name
	 */
	public KafkaDebitCardEventPublisher(
			KafkaTemplate<String, Object> kafkaTemplate,
			@Value("${bank.kafka.topics.card-purchase}") String purchaseTopic) {
		this.kafkaTemplate = kafkaTemplate;
		this.purchaseTopic = purchaseTopic;
	}

	/**
	 * Publishes a pending purchase keyed by card.
	 *
	 * @param movement pending movement
	 */
	@Override
	public Completable publishPurchase(CardMovement movement) {
		Objects.requireNonNull(movement.accountId(), "A linked account is required to publish a purchase");
		CompletableFuture<?> send = kafkaTemplate.send(purchaseTopic, movement.cardId(), new CardPurchaseEvent(
				movement.id(), movement.cardId(), movement.accountId(), movement.customerId(),
				movement.amount(), movement.merchant(), movement.occurredAt()));
		return Completable.fromFuture(send);
	}
}
