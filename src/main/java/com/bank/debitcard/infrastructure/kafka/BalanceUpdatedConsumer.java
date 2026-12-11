package com.bank.debitcard.infrastructure.kafka;

import com.bank.debitcard.application.port.out.AccountBalanceProjectionPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Maintains the local account balance projection from account-service events.
 */
@Component
public class BalanceUpdatedConsumer {

	private static final Logger log = LoggerFactory.getLogger(BalanceUpdatedConsumer.class);

	private final AccountBalanceProjectionPort balanceProjectionPort;

	private final ObjectMapper objectMapper;

	/**
	 * Creates the consumer.
	 *
	 * @param balanceProjectionPort balance projection port
	 * @param objectMapper JSON mapper
	 */
	public BalanceUpdatedConsumer(
			AccountBalanceProjectionPort balanceProjectionPort, ObjectMapper objectMapper) {
		this.balanceProjectionPort = balanceProjectionPort;
		this.objectMapper = objectMapper;
	}

	/**
	 * Consumes one balance-updated event.
	 *
	 * @param payload JSON event
	 */
	@KafkaListener(topics = "${bank.kafka.topics.balance-updated}")
	public void consume(String payload) {
		try {
			AccountBalanceUpdatedEvent event = objectMapper.readValue(payload, AccountBalanceUpdatedEvent.class);
			BigDecimal balance = event.balance();
			balanceProjectionPort.updateBalance(event.accountId(), event.customerId(), balance)
					.blockingAwait();
		} catch (Exception exception) {
			log.error("Could not process balance-updated event: {}", payload, exception);
			throw new IllegalStateException("Could not process balance-updated event", exception);
		}
	}
}
