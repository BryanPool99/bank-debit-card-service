package com.bank.debitcard.infrastructure.kafka;

import com.bank.debitcard.application.port.out.DebitCardEventPublisherPort;
import com.bank.debitcard.domain.CardMovement;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaDebitCardEventPublisher implements DebitCardEventPublisherPort {

	private final KafkaTemplate<String, Object> kafkaTemplate;
	private final String topic;

	public KafkaDebitCardEventPublisher(
			KafkaTemplate<String, Object> kafkaTemplate,
			@Value("${bank.kafka.topics.card-purchase}") String topic) {
		this.kafkaTemplate = kafkaTemplate;
		this.topic = topic;
	}

	@Override
	public void publishPurchase(CardMovement movement) {
		kafkaTemplate.send(topic, movement.cardId(),
				new CardPurchaseEvent(movement.id(), movement.cardId(), movement.amount(),
						movement.merchant(), movement.occurredAt()));
	}
}
