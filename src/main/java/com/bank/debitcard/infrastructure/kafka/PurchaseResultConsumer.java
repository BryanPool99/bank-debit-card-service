package com.bank.debitcard.infrastructure.kafka;

import com.bank.debitcard.application.port.in.DebitCardUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes purchase results published by the account service.
 */
@Component
public class PurchaseResultConsumer {

	private static final Logger log = LoggerFactory.getLogger(PurchaseResultConsumer.class);

	private final DebitCardUseCase useCase;

	private final ObjectMapper objectMapper;

	/**
	 * Creates the consumer.
	 *
	 * @param useCase debit-card use case
	 * @param objectMapper JSON mapper
	 */
	public PurchaseResultConsumer(DebitCardUseCase useCase, ObjectMapper objectMapper) {
		this.useCase = useCase;
		this.objectMapper = objectMapper;
	}

	/**
	 * Consumes one purchase result event.
	 *
	 * @param payload JSON event
	 */
	@KafkaListener(topics = "${bank.kafka.topics.purchase-result}")
	public void consume(String payload) {
		try {
			PurchaseResultEvent event = objectMapper.readValue(payload, PurchaseResultEvent.class);
			useCase.applyPurchaseResult(event.cardId(), event.movementId(), event.approved(), event.reason())
					.blockingGet();
		} catch (Exception exception) {
			log.error("Could not process purchase result event: {}", payload, exception);
			throw new IllegalStateException("Could not process purchase result event", exception);
		}
	}
}
