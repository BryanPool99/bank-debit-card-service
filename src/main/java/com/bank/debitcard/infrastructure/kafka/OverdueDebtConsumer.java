package com.bank.debitcard.infrastructure.kafka;

import com.bank.debitcard.application.port.in.DebitCardUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Applies overdue-debt events to the local projection and customer cards.
 */
@Component
public class OverdueDebtConsumer {

	private static final Logger log = LoggerFactory.getLogger(OverdueDebtConsumer.class);

	private final DebitCardUseCase useCase;

	private final ObjectMapper objectMapper;

	/**
	 * Creates the consumer.
	 *
	 * @param useCase debit-card use case
	 * @param objectMapper JSON mapper
	 */
	public OverdueDebtConsumer(DebitCardUseCase useCase, ObjectMapper objectMapper) {
		this.useCase = useCase;
		this.objectMapper = objectMapper;
	}

	/**
	 * Consumes one overdue-debt event.
	 *
	 * @param payload JSON event
	 */
	@KafkaListener(topics = "${bank.kafka.topics.overdue-debt}")
	public void consume(String payload) {
		try {
			OverdueDebtEvent event = objectMapper.readValue(payload, OverdueDebtEvent.class);
			useCase.applyOverdueStatus(event.customerId(), event.creditId(), event.status(), event.reason())
					.blockingAwait();
		} catch (Exception exception) {
			log.error("Could not process overdue-debt event: {}", payload, exception);
			throw new IllegalStateException("Could not process overdue-debt event", exception);
		}
	}
}
